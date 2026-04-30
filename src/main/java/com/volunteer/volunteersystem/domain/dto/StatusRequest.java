package com.volunteer.volunteersystem.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "状态变更请求（封禁/解封等）")
public class StatusRequest {

    @Schema(description = "目标记录ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(description = "目标状态：1-启用 0-禁用", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer status;
}
