package com.volunteer.volunteersystem.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "登录响应数据")
public class LoginRequestVO {

    @Schema(description = "用户ID", example = "1")
    private Long id;

    @Schema(description = "用户名", example = "admin")
    private String username;

    @Schema(description = "真实姓名", example = "张三")
    private String realName;

    @Schema(description = "手机号", example = "13800138000")
    private String phone;

    @Schema(description = "身份证号")
    private String idCard;

    @Schema(description = "用户类型：1-志愿者 2-组织者 3-管理员", example = "1")
    private Integer userType;

    @Schema(description = "居住社区", example = "阳光社区")
    private String community;

    @Schema(description = "擅长技能", example = "急救,翻译")
    private String skills;

    @Schema(description = "头像URL")
    private String avatar;

    @Schema(description = "邮箱", example = "zhangsan@example.com")
    private String email;

    @Schema(description = "地址", example = "北京市朝阳区")
    private String address;

    @Schema(description = "累计服务时长（小时）", example = "120.5")
    private BigDecimal totalHours;

    @Schema(description = "累计积分", example = "500")
    private Integer totalPoints;

    @Schema(description = "星级", example = "3")
    private Integer starLevel;

    @Schema(description = "状态：1-正常 0-禁用", example = "1")
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    @Schema(description = "当前可用积分", example = "500")
    private Integer points;

    @Schema(description = "JWT 认证令牌", example = "eyJhbGciOiJIUzI1NiJ9...")
    private String token;
}
