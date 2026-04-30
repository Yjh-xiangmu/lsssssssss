package com.volunteer.volunteersystem.Entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 补录申请实体类
 */
@Data
@TableName("makeup_record")
public class MakeupRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long volunteerId;
    private Long activityId;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
    private String reason;
    private String proofImages;
    private Integer auditStatus;  // 0-待审核 1-通过 2-拒绝
    private String rejectReason;

    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}