package com.xx.pan.server.modules.user.context;

import com.xx.pan.server.modules.user.entity.RPanUser;
import lombok.Data;

import java.io.Serializable;

/**
 * @Description
 * @Date 2025/8/22 16:43
 */
@Data
public class UserLoginContext implements Serializable {
    public static final long serialVersionUID = 1L;
    private String username;
    private String password;
    private RPanUser entity;
    private String accessToken;

}
