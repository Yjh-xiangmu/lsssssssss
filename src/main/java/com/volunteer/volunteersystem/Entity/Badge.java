package com.volunteer.volunteersystem.Entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 勋章定义实体类
 */
@Data
@TableName("badge")
@Schema(description = "勋章定义")
public class Badge {

    @TableId(type = IdType.AUTO)
    @Schema(description = "勋章ID")
    private Integer id;

    @Schema(description = "勋章名称", example = "初心勋章")
    private String name;

    @Schema(description = "勋章描述", example = "完成首次志愿服务")
    private String description;

    @Schema(description = "勋章图标（Emoji）", example = "🌱")
    private String icon;

    @Schema(description = "解锁条件类型: FIRST_SERVICE/HOURS_100/ACTIVITY_10/CONTINUOUS_3M/ALL_TYPE")
    private String conditionType;

    @Schema(description = "条件阈值", example = "1")
    private Integer conditionValue;

    @Schema(description = "勋章等级：1普通 2稀有 3传说", example = "1")
    private Integer level;

    @Schema(description = "排序序号")
    private Integer sortOrder;

    @Schema(description = "状态：1启用 0禁用")
    private Integer status;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
