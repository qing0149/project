package com.xx.pan.server.modules.user.constants;

/**
 * @Description 用户模块的常量类
 * @Date 2025/8/22 17:07
 */
public interface USerConstants {
    /**
     * 登录用户的用户ID的key
     */
    String LOGIN_USER_ID = "LOGIN_USER_ID";
    /**
     * 一天毫秒时间
     */
    Long ONE_DAY_LONG=24L*60L*60L*1000L;
    /**
     * 用户登录缓存前缀
     */
//    String USER_LOGIN_PREFIX_JWT="USER_LOGIN_PREFIX_JWT:";
    String USER_LOGIN_PREFIX="USER_LOGIN:";

}
