package com.xx.pan.server.modules.user;

import cn.hutool.core.lang.Assert;
import com.xx.core.exception.model.ServiceException;
import com.xx.core.utils.excel.ExcelUtils;
import com.xx.core.utils.excel.config.ExcelExportConfig;
import com.xx.pan.server.RPanServerLauncher;
import com.xx.pan.server.modules.file.service.IUserFileService;
import com.xx.pan.server.modules.user.context.UserRegisterContext;
import com.xx.pan.server.modules.user.mapper.RPanUserMapper;
import com.xx.pan.server.modules.user.service.IUserService;

import com.zaxxer.hikari.HikariDataSource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.condition.SpringBootCondition;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

/**
 * @Description
 * @Date 2025/8/20 4:44
 */
//@Runwith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = RPanServerLauncher.class)
@Transactional
@Slf4j
@ActiveProfiles("test")
public class UserTest {
    @Autowired
    ApplicationContext context;
    //    @Qualifier("UserFileService")
    @Autowired
    IUserFileService iUserFileService;
    @Autowired
    IUserService iUserService;
    @Autowired
    RPanUserMapper rPanUserMapper;
    @Value("${excel.templates.worker}")
    private String templatePath;
    @Test
    public void testExcel() throws Exception {
        System.out.println("模板路径: " + templatePath); // 添加这行
        List<Object> users = new ArrayList<>();
        users.add(new User("张三", 25, new Date(), 10000.50, true, "1"));
        users.add(new User("李四", 30, new Date(), 15000.75, false, "2"));
        users.add(new User("王五", 30, new Date(), 15800.75, false, "3"));
        users.add(new User("赵6", 30, new Date(), 150880.75, false, "4"));
        ExcelExportConfig config = new ExcelExportConfig();
//        config.setTemplatePath("C:\\Users\\30627\\Desktop\\code\\project\\r-pan\\src\\test\\java\\com\\xx\\pan\\server\\modules\\user\\worker.xlsx"); // Excel模板文件
//        String templatePath="classpath:templates/worker.xlsx";
        config.setTemplatePath(templatePath); // Excel模板文件
        config.setOutputPath("output.xlsx");
        config.setDataList(users);
        ExcelUtils.exportExcel(config);
    }
    @Test
    public void testResourceExists() {
        String path = "templates/worker.xlsx";
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream(path);
        if (inputStream != null) {
            System.out.println("资源找到: " + path);
            try {
                inputStream.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            System.out.println("资源未找到: " + path);

            // 列出所有可用的资源
            try {
                java.net.URL url = getClass().getClassLoader().getResource("templates/");
                if (url != null) {
                    System.out.println("templates 目录内容: " + java.util.Arrays.toString(new java.io.File(url.getFile()).list()));
                }
            } catch (Exception e) {
                System.out.println("无法列出 templates 目录内容: " + e.getMessage());
            }
        }
    }
    @Test
    public void testFrameWork() {

        try {
            DataSource dataSource = context.getBean(DataSource.class);
            System.out.println("数据源配置成功: " + dataSource.getClass().getName());
        } catch (Exception e) {
            System.err.println("数据源配置失败: " + e.getMessage());
        }
    }

    @Test
    public void testFrameWor2() {
    }

    @Test
//    @Transactional
    public void testRegisterUser() throws ServiceException {
        UserRegisterContext context = new UserRegisterContext();
        context.setUsername("imooc");
        context.setPassword("123456");
        context.setQuestion("question");
//        context.setAnswer("answer");
        context.setAnswer("null");
        Long register = iUserService.register(context);
        Assert.isTrue(register.longValue() > 0L);
    }

    @Test
    public void testLogConfiguration() {
        System.out.println("=== 日志配置诊断 ===");
        // 检查日志级别
        ch.qos.logback.classic.Logger rootLogger = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
        System.out.println("Root日志级别: " + rootLogger.getLevel());

        ch.qos.logback.classic.Logger sqlLogger = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger("java.sql");
        System.out.println("SQL日志级别: " + sqlLogger.getLevel());

        ch.qos.logback.classic.Logger mybatisLogger = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger("org.apache.ibatis");
        System.out.println("MyBatis日志级别: " + mybatisLogger.getLevel());

        // 检查过滤器是否加载
        System.out.println("=== 检查完成 ===");
    }

    @Test
    public void testSlowSql() {
        String s = rPanUserMapper.testSlowSQl(1);
        log.info(s);

    }

}
