package com.volunteer.volunteersystem.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "服务记录审核请求")
public class AuditServiceRecordRequest {

    @Schema(description = "服务记录ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(description = "审核状态：1-通过 2-驳回", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer status;
}
