package com.xx.pan.server.modules.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xx.cache.core.CacheConstants;
import com.xx.core.constant.UserModuleConstants;
import com.xx.core.exception.model.ServiceException;
import com.xx.core.jwt.JwtBuilder;
import com.xx.core.jwt.JwtConfig;
import com.xx.core.utils.security.IdUtil;
import com.xx.core.utils.security.PasswordUtil;
import com.xx.pan.server.modules.file.constants.FileConstants;
import com.xx.pan.server.modules.file.context.CreateFolderContext;
import com.xx.pan.server.modules.file.service.IUserFileService;
import com.xx.pan.server.modules.user.constants.UserConstants;
import com.xx.pan.server.modules.user.context.UserLoginContext;
import com.xx.pan.server.modules.user.context.UserRegisterContext;
import com.xx.pan.server.modules.user.converter.UserConverter;
import com.xx.pan.server.modules.user.entity.RPanUser;
import com.xx.pan.server.modules.user.mapper.RPanUserMapper;
import com.xx.pan.server.modules.user.service.IUserService;
import com.xx.web.common.UserBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Objects;

/**
 * @description 针对表【r_pan_user(用户信息表)】的数据库操作Service实现
 */
@Service(value = "UserService")
public class UserServiceImpl extends ServiceImpl<RPanUserMapper, RPanUser> implements IUserService {
    @Autowired
    private UserConverter userConverter;
    @Autowired
    private IUserFileService iUserFileService;
    @Autowired
    private CacheManager cacheManager;

    /**
     * 用户注册的业务实现
     * 需要实现功能
     * 1.注册用户信息
     * 2.创建用户根本目录信息
     * 需要实现技术难点
     * 1.该业务是幂等的
     * 2，需要保障用户名全局唯一
     *
     * @param userRegisterContext
     * @return
     */

    @Override
    public Long register(UserRegisterContext userRegisterContext) throws ServiceException {
        assembleUserEntity(userRegisterContext);
        doRegister(userRegisterContext);
        createUserRootFolder(userRegisterContext);
        return userRegisterContext.getEntity().getUserId();
    }

    /**
     * 1.用户登陆实现
     * 2.生成具有时效性的accessToken
     * 3.将accessToken缓存起来，和用户基本信息
     *
     * @param userLoginContext
     * @return
     */
    @Override
    public String login(UserLoginContext userLoginContext) {
        checkLoginInfo(userLoginContext);
        generateAndSaveAccessTokenAndSaveUserBean(userLoginContext);
        return userLoginContext.getAccessToken();
    }

    /**
     * 用户推出登录缓存
     *
     * @param userId
     * @return
     */

    @Override
    public void exit(Long userId) {
        try {
            Cache cache = cacheManager.getCache(CacheConstants.CACHE_NAME);
            cache.evict(UserModuleConstants.USER_LOGIN_JWT_PREFIX + userId);
            cache.evict(UserModuleConstants.USER_LOGIN_PREFIX + userId);
        } catch (Exception e) {
            throw new ServiceException("退出失败");
        }
    }


    /**
     * 生成并保护登陆后凭证
     *
     * @param userLoginContext
     */

    private void generateAndSaveAccessTokenAndSaveUserBean(UserLoginContext userLoginContext) {
        RPanUser entity = userLoginContext.getEntity();
        String accessToken = JwtBuilder.generateToken(
                JwtConfig.builder()
                        .subject(userLoginContext.getUsername())
                        .value(entity.getUserId())
                        .expire(UserModuleConstants.ONE_DAY_LONG) // 24小时
                        .build()
        );
        userLoginContext.setAccessToken(accessToken);
        Cache cache = cacheManager.getCache(CacheConstants.CACHE_NAME);
        cache.put(UserModuleConstants.USER_LOGIN_JWT_PREFIX + entity.getUserId(), accessToken);
        UserBean userBean = new UserBean();
        userBean.setUserId(entity.getUserId());
        userBean.setAccessToken(accessToken);
        cache.put(UserModuleConstants.USER_LOGIN_PREFIX+ entity.getUserId(), userBean);
    }

    /**
     * 校验用户名密码
     *
     * @param userLoginContext
     */
    private void checkLoginInfo(UserLoginContext userLoginContext) {
        String username = userLoginContext.getUsername();
        String password = userLoginContext.getPassword();
        RPanUser entity = getRPanUserByUserName(username);
        if (Objects.isNull(entity)) {
            throw new ServiceException("用户名称不存在");
        }
        String salt = entity.getSalt();
        String encPassword = PasswordUtil.encryptPassword(salt, password);
        String dbPassword = entity.getPassword();
        if (!Objects.equals(encPassword, dbPassword)) {
            throw new ServiceException("密码信息不正确");
        }
        userLoginContext.setEntity(entity);
    }

    /**
     * 获取用户实体信息
     *
     * @param username
     * @return
     */

    private RPanUser getRPanUserByUserName(String username) {
        LambdaQueryWrapper<RPanUser> qw = new LambdaQueryWrapper<>();
        qw.eq(RPanUser::getUsername, username);
        return getOne(qw);
    }

    /**
     * @param userRegisterContext
     */

    private void createUserRootFolder(UserRegisterContext userRegisterContext) throws ServiceException {
        CreateFolderContext createFolderContext = new CreateFolderContext();
        createFolderContext.setParentId(FileConstants.TOP_PARENT_ID);
        createFolderContext.setUserId(userRegisterContext.getEntity().getUserId());
        createFolderContext.setFolderName(FileConstants.ALL_FILE_CN_STR);
        iUserFileService.createFolder(createFolderContext);
    }

    /**
     * 实现注册用户的业务
     * 需要捕获数据唯一所以
     *
     * @param userRegisterContext
     */
    private void doRegister(UserRegisterContext userRegisterContext) throws ServiceException {
        RPanUser entity = userRegisterContext.getEntity();
        if (Objects.nonNull(entity)) {
            try {
                if (!save(entity)) {
                    throw new ServiceException("用户注册失败");
                }
            } catch (DuplicateKeyException e) {
                throw new ServiceException("用户名已存在");
            }
        }
    }

    /**
     * 实体转换
     *
     * @param context
     */
    private void assembleUserEntity(UserRegisterContext context) {
        RPanUser entity = userConverter.userRegisterContext2RPanUser(context);
        String salt = PasswordUtil.getSalt(), dbPassword = PasswordUtil.encryptPassword(salt, context.getPassword());
        entity.setUserId(IdUtil.get());
        entity.setSalt(salt);
        entity.setPassword(dbPassword);
        entity.setCreateTime(new Date());
        entity.setUpdateTime(new Date());
        context.setEntity(entity);
    }
}




