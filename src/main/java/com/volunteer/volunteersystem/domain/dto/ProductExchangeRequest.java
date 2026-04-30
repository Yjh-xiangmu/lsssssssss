package com.volunteer.volunteersystem.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "商品兑换请求")
public class ProductExchangeRequest {

    @Schema(description = "志愿者ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long volunteerId;

    @Schema(description = "商品ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long productId;

    @Schema(description = "兑换数量", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer quantity;

    @Schema(description = "收件人姓名", example = "张三", requiredMode = Schema.RequiredMode.REQUIRED)
    private String receiverName;

    @Schema(description = "收件人手机号", example = "13800138000", requiredMode = Schema.RequiredMode.REQUIRED)
    private String receiverPhone;

    @Schema(description = "收件人地址", example = "北京市朝阳区xxx路xxx号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String receiverAddress;
}
