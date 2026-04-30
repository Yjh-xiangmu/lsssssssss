package com.volunteer.volunteersystem.service;

import com.volunteer.volunteersystem.Entity.Enrollment;

import java.util.List;
import java.util.Map;

public interface EnrollmentService {
    /**
     * 报名活动
     */
    boolean enrollActivity(Long activityId, Long volunteerId);

    /**
     * 报名活动（含免审核自动通过逻辑）
     */
    String enrollActivityWithAutoAudit(Long activityId, Long volunteerId);

    /**
     * 取消报名
     */
    boolean cancelEnrollment(Long activityId, Long volunteerId);

    /**
     * 取消报名（含签到检查）
     */
    String cancelEnrollmentWithCheck(Long activityId, Long volunteerId);

    /**
     * 检查是否已报名
     */
    boolean checkEnrolled(Long activityId, Long volunteerId);

    /**
     * 获取某活动的详细报名名单
     */
    List<Map<String, Object>> getActivityEnrollments(Long activityId);

    /**
     * 报名审核
     */
    String auditEnrollment(Long id, Integer status, String remark);

    /**
     * 签到
     */
    String checkIn(Long id);

    /**
     * 签退
     */
    String checkOut(Long id);

    /**
     * 修改时长
     */
    String updateHours(Long id, Double hours);

    /**
     * 确认发放时长和积分（核心结算接口）
     */
    String confirmHours(Long id);
}
