package com.xx.pan.server.common.annotation;

import java.lang.annotation.*;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface SqlMonitor {
    // 超时阈值，单位毫秒；如果不设置则取 yml 中的 slow-threshold
    long timeout() default -1;
}
