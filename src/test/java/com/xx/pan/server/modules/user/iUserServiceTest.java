package com.xx.pan.server.modules.user;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import com.xx.core.exception.model.ServiceException;
import com.xx.core.utils.excel.ExcelUtils;
import com.xx.core.utils.excel.config.ExcelExportConfig;
import com.xx.pan.server.RPanServerLauncher;
import com.xx.pan.server.modules.file.service.IUserFileService;
import com.xx.pan.server.modules.user.context.UserLoginContext;
import com.xx.pan.server.modules.user.context.UserRegisterContext;
import com.xx.pan.server.modules.user.mapper.RPanUserMapper;
import com.xx.pan.server.modules.user.service.IUserService;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @Description
 * @Date 2025/8/20 4:44
 */
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = RPanServerLauncher.class)
@Transactional
@Slf4j
//@ActiveProfiles("test")
public class iUserServiceTest {
    @Autowired
    IUserFileService iUserFileService;
    @Autowired
    IUserService iUserService;

    private static final String USER_NAME = "imooc";
    private static final String PASSWORD = "12345678";

    @Test
//    @Transactional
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
}
