package com.volunteer.volunteersystem.Entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 活动实体类
 */
@Data
@TableName("activity")
@Schema(description = "活动信息")
public class Activity {

    @TableId(type = IdType.AUTO)
    @Schema(description = "活动ID", example = "1")
    private Long id;

    @Schema(description = "活动名称", example = "社区环保志愿活动", requiredMode = Schema.RequiredMode.REQUIRED)
    private String title;

    @Schema(description = "封面图URL", example = "http://example.com/cover.jpg")
    private String coverImage;

    @Schema(description = "活动类型", example = "环保")
    private String activityType;

    @Schema(description = "服务区域", example = "朝阳区")
    private String area;

    @Schema(description = "招募人数", example = "50")
    private Integer recruitCount;

    @Schema(description = "已报名人数", example = "30")
    private Integer enrolledCount;

    @Schema(description = "预计时长（小时）", example = "3.0")
    private BigDecimal estimatedHours;

    @Schema(description = "奖励积分", example = "100")
    private Integer rewardPoints;

    @Schema(description = "报名开始时间", example = "2024-01-15 09:00:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime signupStartTime;

    @Schema(description = "报名结束时间", example = "2024-01-20 18:00:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime signupEndTime;

    @Schema(description = "活动开始时间", example = "2024-01-25 09:00:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime activityStartTime;

    @Schema(description = "活动结束时间", example = "2024-01-25 12:00:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime activityEndTime;

    @Schema(description = "活动详情内容")
    private String content;

    @Schema(description = "是否需要审核：0-不需要 1-需要", example = "1")
    private Integer needAudit;

    @Schema(description = "组织者ID", example = "2")
    private Long organizerId;

    @Schema(description = "状态：0-草稿 1-招募中 2-进行中 3-已结束", example = "1")
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建时间", hidden = true)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间", hidden = true)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
