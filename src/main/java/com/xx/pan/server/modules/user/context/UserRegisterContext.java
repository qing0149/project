package com.xx.pan.server.modules.user.context;

import com.xx.pan.server.modules.user.entity.RPanUser;
import lombok.Data;

import java.io.Serializable;

/**
 * @Description 用户业务的上下文对象
 * @Date 2025/8/14 12:15
 */
@Data
public class UserRegisterContext implements Serializable {
    public static final long serialVersionUID = 1L;

    private String username;

    private String password;

    private String question;

    private String answer;
    //    用户实体对象
    private RPanUser entity;
}
