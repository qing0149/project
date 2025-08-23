package com.xx.pan.server.modules.user.po;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.io.Serializable;

/**
 * @Description
 * @Date 2025/8/13 14:59
 */
@Schema(name = "用户注册参数")
@Data
public class UserLoginPo implements Serializable {
    public static final long serialVersionUID = 1L;
    @Schema(description = "用户名称", required = true)
    @NotBlank
    @Pattern(regexp = "^[0-9A-Za-z]{6,16}$")
    private String username;

    @Schema(description = "密码")
    @NotBlank
    @Length(min = 8, max = 16, message = "请输入8-16位的密码")
    private String password;
}
