package com.xx.pan.server.modules.user.controller;


import cn.hutool.core.lang.Assert;
import com.xx.core.exception.model.ServiceException;
import com.xx.core.rest.R;
import com.xx.core.utils.excel.ExcelUtils;
import com.xx.core.utils.excel.config.ExcelExportConfig;
import com.xx.core.utils.security.IdUtil;
import com.xx.pan.server.common.annotation.LoginIgnore;
import com.xx.pan.server.modules.user.context.UserLoginContext;
import com.xx.pan.server.modules.user.context.UserRegisterContext;
import com.xx.pan.server.modules.user.converter.UserConverter;
import com.xx.pan.server.modules.user.po.UserLoginPo;
import com.xx.pan.server.modules.user.po.UserRegisterPo;
import com.xx.pan.server.modules.user.service.IUserService;
import com.xx.web.common.UserContextHolder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

/**
 * @Description 该用户米快的空城起
 * @Date 2025/8/12 23:12
 */
@RestController
@RequestMapping("/admin")
@Tag(name = "用户管理", description = "用户管理用hi")
@Slf4j
public class UserController{

    @Autowired
    @Qualifier("UserService")
    private IUserService iUserService;
    @Autowired
    private UserConverter userConverter;
    @Value("${excel.templates.worker}")
    private String templatePath;

    @PostMapping("/register")
    @Operation(summary = "注册", description = "测试测接口")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "用户查询成功"),
            @ApiResponse(responseCode = "404", description = "用户不存在"),
            @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    @LoginIgnore
    public R register(@Validated @RequestBody UserRegisterPo po) throws ServiceException {
        UserRegisterContext userRegisterContext = userConverter.UserRegisterPo2Context(po);
        Long userId = iUserService.register(userRegisterContext);
        return R.data(IdUtil.encrypt(userId));
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录接口", description = "该几口提供用户登录功能，成功登录之后会返回accessToken提后后续服务使用")
//    @ApiResponses()
    @LoginIgnore
    public R login(@Validated @RequestBody UserLoginPo po) throws ServiceException {
        UserLoginContext userLoginContext = userConverter.userLoginPo2UserLoginContext(po);
        String accessToken = iUserService.login(userLoginContext);
        return R.data(accessToken);
    }

    @PostMapping("/exit")
    @Operation(summary = "用户登出")
    public R exit() throws ServiceException {
        Long userId = UserContextHolder.getUserId();
        iUserService.exit(userId);
        return R.data("退出登录成功");
    }


    @GetMapping("/test")
    public void test() throws ServiceException {
        UserRegisterContext context = new UserRegisterContext();
        context.setUsername("imooc");
        context.setPassword("123456");
        context.setQuestion("question");
        context.setAnswer("answer");
        Long register = iUserService.register(context);
        Assert.isTrue(register.longValue() > 0L);
    }

    @GetMapping("/testExcelExport")
    public void testExcelExport(@RequestBody List<User> users, HttpServletResponse response) throws Exception {
        ExcelExportConfig config = new ExcelExportConfig();
        config.setTemplatePath(templatePath);
        config.setFileName("workerTemplate");
        config.setDataList(Collections.singletonList(users));
        ExcelUtils.exportExcel(config, response);
    }

}
