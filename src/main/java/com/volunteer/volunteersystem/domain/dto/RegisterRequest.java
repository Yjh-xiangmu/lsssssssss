package com.volunteer.volunteersystem.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
@Schema(description = "用户注册请求")
public class RegisterRequest {

    @Schema(description = "用户名", example = "volunteer01", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "用户名不能为空")
    private String username;

    @Schema(description = "密码", example = "123456", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "密码不能为空")
    private String password;

    @Schema(description = "真实姓名", example = "张三", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    @Schema(description = "手机号", example = "13800138000")
    private String phone;

    @Schema(description = "邮箱", example = "example@163.com", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "邮箱不能为空")
    @Pattern(regexp = "^[a-zA-Z0-9._%+-]+@(163\\.com|qq\\.com|gmail\\.com|outlook\\.com|hotmail\\.com|126\\.com|sina\\.com|foxmail\\.com|yeah\\.net|139\\.com|189\\.cn|sohu\\.com|aliyun\\.com|icloud\\.com|mail\\.com|yahoo\\.com|protonmail\\.com)$", message = "邮箱格式不正确，请使用常见邮箱如@163.com、@qq.com等")
    private String email;

    @Schema(description = "身份证号", example = "110101199001011234")
    private String idCard;

    @Schema(description = "居住社区", example = "阳光社区")
    private String community;

    @Schema(description = "擅长技能", example = "急救,翻译")
    private String skills;

    @Schema(description = "用户类型：1-志愿者 2-组织者", example = "1")
    private Integer userType;
}
