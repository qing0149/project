package com.xx.pan.server.modules.user.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xx.core.exception.model.ServiceException;
import com.xx.core.rest.ResponseCode;
import com.xx.core.utils.security.IdUtil;
import com.xx.core.utils.security.PasswordUtil;
import com.xx.pan.server.modules.file.constants.FileConstants;
import com.xx.pan.server.modules.file.context.CreateFolderContext;
import com.xx.pan.server.modules.file.service.IFileService;
import com.xx.pan.server.modules.file.service.IUserFileService;
import com.xx.pan.server.modules.user.context.UserRegisterContext;
import com.xx.pan.server.modules.user.converter.UserConverter;
import com.xx.pan.server.modules.user.entity.RPanUser;
import com.xx.pan.server.modules.user.service.IUserService;
import com.xx.pan.server.modules.user.mapper.RPanUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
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
            } catch (ServiceException e) {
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




