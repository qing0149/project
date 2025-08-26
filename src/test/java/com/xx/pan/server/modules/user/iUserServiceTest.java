package com.xx.pan.server.modules.user;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import com.xx.cache.core.CacheConstants;
import com.xx.core.constant.RConstants;
import com.xx.core.constant.UserModuleConstants;
import com.xx.core.exception.model.ServiceException;
import com.xx.core.utils.excel.ExcelUtils;
import com.xx.core.utils.excel.config.ExcelExportConfig;
import com.xx.pan.server.RPanServerLauncher;
import com.xx.pan.server.modules.file.service.IUserFileService;
import com.xx.pan.server.modules.user.context.UserLoginContext;
import com.xx.pan.server.modules.user.context.UserRegisterContext;
import com.xx.pan.server.modules.user.mapper.RPanUserMapper;
import com.xx.pan.server.modules.user.service.IUserService;
import com.xx.web.common.UserBean;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.context.ApplicationContext;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @Description
 * @Date 2025/8/20 4:44
 */
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = RPanServerLauncher.class)

@Slf4j
//@ActiveProfiles("test")
public class iUserServiceTest {

    @Autowired
    CacheManager cacheManager;
    @Autowired
    RedisTemplate redisTemplate;
    //Spring 框架
    @Autowired
    private PlatformTransactionManager transactionManager;
    //JTA的标准,需要JTA时候使用
//    @Autowired
//    private TransactionManager transactionManager;
    private static final Logger SQL_LOGGER =LoggerFactory.getLogger("SQL_LOGGER");

    @Test
    @Transactional
    public void testCacheManager() {
        Cache cache = cacheManager.getCache(CacheConstants.CACHE_NAME);
        TransactionStatus status = transactionManager.getTransaction(new DefaultTransactionDefinition());
        cache.put("name", "value");
        transactionManager.commit(status);  // 手动提交事务
        String value = cache.get("name", String.class);
        System.out.println("事务未提交:" + value);  // 能正常输出
//        transactionManager.rollback(status);
    }


    @Test
    @Transactional
    public void testRedisTemplate() {
        redisTemplate.opsForValue().set("name2", "value2");
        Object o = redisTemplate.opsForValue().get("name");
        System.out.println(o);
    }

    @Autowired
    IUserFileService iUserFileService;
    @Autowired
    IUserService iUserService;

    private static final String USER_NAME = "imooc";
    private static final String PASSWORD = "12345678";

    @Test
    @Transactional
    public void testRegisterUser() throws ServiceException {
        UserRegisterContext context = getUserRegisterContext();
        Long register = iUserService.register(context);
        Assert.isTrue(register.longValue() > 0L);
    }

    private static UserRegisterContext getUserRegisterContext() {
        UserRegisterContext context = new UserRegisterContext();
        context.setUsername(USER_NAME);
        context.setPassword(PASSWORD);
        context.setQuestion("question");
//        context.setAnswer("answer");
        context.setAnswer("null");
        return context;
    }


    /**
     * 测试登录成功
     */
    /*****private****/
//    @Test(expected = ServiceException.class)
    @Test
    @Transactional
    public void loginSuccess() {
        UserRegisterContext context = getUserRegisterContext();
        Long register = iUserService.register(context);
        Assert.isTrue(register.longValue() > 0L);
        UserLoginContext userLoginContext = createUserLoginContext();
        String accessToken = iUserService.login(userLoginContext);
        Assert.isTrue(StrUtil.isNotBlank(accessToken));

    }

    private static UserLoginContext createUserLoginContext() {
        UserLoginContext userLoginContext = new UserLoginContext();
        userLoginContext.setUsername(USER_NAME);
        userLoginContext.setPassword(PASSWORD);
        return userLoginContext;
    }

    /**
     * 测试登录失败，用户名不正确
     */
    @Test
    @Transactional
    public void wrongUsername() {
        UserRegisterContext context = getUserRegisterContext();
        Long register = iUserService.register(context);
        Assert.isTrue(register.longValue() > 0L);
        UserLoginContext userLoginContext = createUserLoginContext();
        userLoginContext.setUsername(USER_NAME + "__");
        String accessToken = iUserService.login(userLoginContext);
        Assert.isTrue(StrUtil.isBlank(accessToken));
    }

    /**
     * 密码不正确
     */
    @Transactional
    @Test
    public void wrongPassword() {
        UserRegisterContext context = getUserRegisterContext();
        Long register = iUserService.register(context);
        Assert.isTrue(register.longValue() > 0L);
        UserLoginContext userLoginContext = createUserLoginContext();
        userLoginContext.setPassword(PASSWORD + "__");
        String accessToken = iUserService.login(userLoginContext);
        Assert.isTrue(StrUtil.isBlank(accessToken));
    }

    /**
     * 退出登录
     */
    @Test
    public void exit() {
//        UserRegisterContext context = getUserRegisterContext();
//        Long register = iUserService.register(context);
//        Assert.isTrue(register.longValue() > 0L);
        UserLoginContext userLoginContext = createUserLoginContext();
        String accessToken = iUserService.login(userLoginContext);
        Assert.isTrue(StrUtil.isNotBlank(accessToken));
        Long userId = userLoginContext.getEntity().getUserId();
        UserBean userBeanObj = userBean.getUserBeanByAccessToken(userId + "");
        boolean b = ObjectUtils.allNotNull(userBeanObj.getUserId(), userBeanObj.getToken());
        boolean b1 = !Objects.isNull(userBeanObj);
        Assert.isTrue(b & b1);
        iUserService.exit(userId);
    }

}
