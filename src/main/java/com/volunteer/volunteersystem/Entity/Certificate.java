package com.volunteer.volunteersystem.Entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("certificate")
public class Certificate {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String certNo;
    private Long volunteerId;
    private Long enrollmentId;
    private Long activityId;
    private String activityTitle;
    private String volunteerName;
    private String organizerName;
    private String issuerCommunity;
    private BigDecimal serviceHours;
    private LocalDate serviceDate;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime issueDate;
    private String filePath;
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
