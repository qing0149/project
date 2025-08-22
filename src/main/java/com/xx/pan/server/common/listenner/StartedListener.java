package com.xx.pan.server.common.listenner;


import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.ansi.AnsiColor;
import org.springframework.boot.ansi.AnsiOutput;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

/**
 * @Description 项目启动成功日志监听器
 * @Date 2025/8/5 14:46
 */
@Component
@Log4j2
@Configuration
public class StartedListener implements ApplicationListener<ApplicationReadyEvent> {
    /**
     * 项目启动成功会在日志中输出对应的启动信息
     *
     * @param applicationReadyEvent
     */
    @Value("${spring.application.name}")
    private String serviceName;
    @Value("${springdoc.swagger-ui.path}")
    private String swaggerUrl;
    @Value("${springdoc.swagger2.title}")
    private String title;

    @Override
    public void onApplicationEvent(ApplicationReadyEvent applicationReadyEvent) {
        String serverPort = applicationReadyEvent.getApplicationContext().getEnvironment().getProperty("server.port");
        String serverUrl = String.format("http://%s:%s", "127.0.0.1", serverPort);
        log.info(serviceName + "服务启动:" + serverUrl);
        if (checkShowServerDoc(applicationReadyEvent.getApplicationContext())) {
            log.info(title+":"+serverUrl +swaggerUrl);
        }
    }

    /**
     * 校验是否开启了接口文档
     *
     * @param applicationContext
     * @return
     */
    private boolean checkShowServerDoc(ConfigurableApplicationContext applicationContext) {
        Boolean showFlag = applicationContext.getEnvironment().getProperty("swagger2.show", Boolean.class, true);
        boolean swaggerConfig = applicationContext.containsBean("swaggerConfig");
        return showFlag && swaggerConfig;
    }
}
