package com.xx.pan.server;

import com.xx.core.constant.RConstants;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Description
 * @Date 2025/8/5 12:33
 */
@SpringBootApplication(scanBasePackages = RConstants.BASE_COMPONENT_SCAN_PATH)
@ServletComponentScan(basePackages = RConstants.BASE_COMPONENT_SCAN_PATH)
@RestController
@EnableTransactionManagement
@MapperScan("com.xx.pan.server.**.mapper")
public class RPanServerLauncher {
    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(RPanServerLauncher.class, args);
    }

}
