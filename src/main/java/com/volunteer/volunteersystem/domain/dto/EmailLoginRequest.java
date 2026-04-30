package com.volunteer.volunteersystem.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "邮箱登录请求")
public class EmailLoginRequest {

    @Schema(description = "邮箱", example = "user@example.com", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "邮箱不能为空")
    private String email;

    @Schema(description = "邮箱验证码", example = "123456", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "验证码不能为空")
    private String code;

    @Schema(description = "图形验证码Key", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "图形验证码Key不能为空")
    private String captchaKey;

    @Schema(description = "图形验证码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "图形验证码不能为空")
    private String captchaCode;

    @Schema(description = "用户类型：1-志愿者 2-组织者 3-管理员", example = "1")
    private Integer userType;
}
