package com.volunteer.volunteersystem.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录请求参数
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "用户登录请求")
public class LoginRequest {

    @Schema(description = "用户名", example = "admin", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "用户名不能为空")
    private String username;

    @Schema(description = "密码", example = "123456", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "密码不能为空")
    private String password;

    @Schema(description = "用户类型：1-志愿者 2-组织者 3-管理员", example = "1")
    private Integer userType;

    @Schema(description = "图形验证码Key")
    private String captchaKey;

    @Schema(description = "图形验证码")
    private String captchaCode;
}
