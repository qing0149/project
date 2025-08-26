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
@Schema(name = "注册用户参数实体对象")
@Data
public class UserRegisterPo implements Serializable {
    @Schema(description = "用户名称", required = true)
    @NotBlank
    @Pattern(regexp = "^[0-9A-Za-z]{6,16}$",message = "用户名格式不对")
    private String username;
    @Schema(description = "密码")
    @NotBlank
    @Length(min = 8, max = 16, message = "请输入8-16位的密码")
    private String password;
    @Schema(description = "密保问题")
    @NotBlank(message = "密保问题不能为空")
    @Length(max = 100, message = "密保米能不能超过100个字")
    private String question;
    @Schema(description = "密码问题")
    @NotBlank(message = "密码问题不能为空")
    @Length(max = 100, message = "密码米能不能超过100个字")
    private String answer;
}
