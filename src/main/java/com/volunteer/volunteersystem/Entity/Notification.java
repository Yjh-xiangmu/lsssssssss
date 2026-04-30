package com.volunteer.volunteersystem.Entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 消息通知实体类
 */
@Data
@TableName("notification")
@Schema(description = "消息通知")
public class Notification {

    @TableId(type = IdType.AUTO)
    @Schema(description = "通知ID")
    private Long id;

    @Schema(description = "接收通知的用户ID")
    private Long userId;

    @Schema(description = "通知标题")
    private String title;

    @Schema(description = "通知内容")
    private String content;

    @Schema(description = "通知类型: ENROLL_RESULT/HOURS_SETTLED/MAKEUP_RESULT/EXCHANGE_SHIPPED/ACTIVITY_CANCELLED/NEW_ENROLLMENT/NEW_MAKEUP/ORGANIZER_PENDING")
    private String type;

    @Schema(description = "关联业务ID(活动ID/兑换记录ID等)")
    private Long relatedId;

    @Schema(description = "是否已读: 0-未读 1-已读")
    private Integer isRead;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
