package com.volunteer.volunteersystem.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "活动报名请求")
public class EnrollRequest {

    @Schema(description = "活动ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long activityId;

    @Schema(description = "志愿者ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long volunteerId;
}
