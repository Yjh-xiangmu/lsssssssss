package com.volunteer.volunteersystem.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "修改服务时长请求")
public class UpdateHoursRequest {

    @Schema(description = "报名记录ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(description = "服务时长（小时）", example = "3.5", requiredMode = Schema.RequiredMode.REQUIRED)
    private Double hours;
}
