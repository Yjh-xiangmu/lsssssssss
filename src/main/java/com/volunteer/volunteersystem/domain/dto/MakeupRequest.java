package com.volunteer.volunteersystem.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "服务补录申请请求")
public class MakeupRequest {

    @Schema(description = "志愿者ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long volunteerId;

    @Schema(description = "活动ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long activityId;

    @Schema(description = "服务开始时间", example = "2024-01-15 09:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
    private String startTime;

    @Schema(description = "服务结束时间", example = "2024-01-15 12:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
    private String endTime;

    @Schema(description = "补录原因", example = "当天签到系统故障，未能正常签到", requiredMode = Schema.RequiredMode.REQUIRED)
    private String reason;

    @Schema(description = "证明材料图片URL，多个用逗号分隔", example = "http://example.com/proof1.jpg,http://example.com/proof2.jpg")
    private String proofImages;
}
