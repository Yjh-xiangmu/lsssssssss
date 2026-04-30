package com.volunteer.volunteersystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.volunteer.volunteersystem.Entity.Activity;
import com.volunteer.volunteersystem.Entity.Enrollment;
import com.volunteer.volunteersystem.Entity.ServiceRecord;
import com.volunteer.volunteersystem.Entity.User;
import com.volunteer.volunteersystem.mapper.ActivityMapper;
import com.volunteer.volunteersystem.mapper.EnrollmentMapper;
import com.volunteer.volunteersystem.mapper.ServiceRecordMapper;
import com.volunteer.volunteersystem.mapper.UserMapper;
import com.volunteer.volunteersystem.service.EnrollmentService;
import com.volunteer.volunteersystem.service.NotificationService;
import com.volunteer.volunteersystem.service.BadgeService;
import com.volunteer.volunteersystem.service.CertificateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class EnrollmentServiceImpl implements EnrollmentService {

    @Autowired
    private EnrollmentMapper enrollmentMapper;

    @Autowired
    private ActivityMapper activityMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ServiceRecordMapper serviceRecordMapper;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private BadgeService badgeService;

    @Autowired
    private CertificateService certificateService;

    @Override
    @Transactional
    public boolean enrollActivity(Long activityId, Long volunteerId) {
        if (checkEnrolled(activityId, volunteerId)) {
            throw new RuntimeException("您已报名该活动");
        }

        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new RuntimeException("活动不存在");
        }

        if (activity.getEnrolledCount() >= activity.getRecruitCount()) {
            throw new RuntimeException("活动已满员");
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setActivityId(activityId);
        enrollment.setVolunteerId(volunteerId);
        enrollment.setAuditStatus(activity.getNeedAudit() == 1 ? 0 : 1);
        enrollment.setRewardStatus(0);

        int result = enrollmentMapper.insert(enrollment);

        if (result > 0) {
            activity.setEnrolledCount(activity.getEnrolledCount() + 1);
            activityMapper.updateById(activity);
        }

        return result > 0;
    }

    @Override
    public String enrollActivityWithAutoAudit(Long activityId, Long volunteerId) {
        // 执行基础报名
        boolean success = enrollActivity(activityId, volunteerId);

        if (success) {
            // 检查活动属性
            Activity activity = activityMapper.selectById(activityId);

            // 判断是否免审核
            if (activity != null && activity.getNeedAudit() == 0 && (activity.getStatus() == 1 || activity.getStatus() == 2)) {
                // 自动更新为已通过
                LambdaUpdateWrapper<Enrollment> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.eq(Enrollment::getActivityId, activityId)
                        .eq(Enrollment::getVolunteerId, volunteerId)
                        .set(Enrollment::getAuditStatus, 1);
                enrollmentMapper.update(null, updateWrapper);
                return "报名成功！该活动免审核，您已直接获得参与资格。";
            }

            // 通知组织者有新的报名申请
            if (activity != null && activity.getOrganizerId() != null) {
                User volunteer = userMapper.selectById(volunteerId);
                String volunteerName = volunteer != null ? volunteer.getRealName() : "志愿者";
                notificationService.sendNotification(
                        activity.getOrganizerId(),
                        "新报名申请",
                        volunteerName + " 报名了活动「" + activity.getTitle() + "」，请及时审核",
                        "NEW_ENROLLMENT",
                        activityId
                );
            }

            return "报名申请已提交，请等待组织者审核";
        } else {
            throw new RuntimeException("报名失败，可能已报名或人数已满");
        }
    }

    @Override
    @Transactional
    public boolean cancelEnrollment(Long activityId, Long volunteerId) {
        LambdaQueryWrapper<Enrollment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Enrollment::getActivityId, activityId)
                .eq(Enrollment::getVolunteerId, volunteerId);
        Enrollment enrollment = enrollmentMapper.selectOne(queryWrapper);

        if (enrollment == null) {
            throw new RuntimeException("未找到报名记录");
        }

        if (enrollment.getSignInTime() != null) {
            throw new RuntimeException("已签到的活动不能取消报名");
        }

        int result = enrollmentMapper.deleteById(enrollment.getId());

        if (result > 0) {
            Activity activity = activityMapper.selectById(activityId);
            if (activity != null && activity.getEnrolledCount() > 0) {
                activity.setEnrolledCount(activity.getEnrolledCount() - 1);
                activityMapper.updateById(activity);
            }
        }

        return result > 0;
    }

    @Override
    public String cancelEnrollmentWithCheck(Long activityId, Long volunteerId) {
        // 查询当前报名状态
        LambdaQueryWrapper<Enrollment> query = new LambdaQueryWrapper<>();
        query.eq(Enrollment::getActivityId, activityId)
                .eq(Enrollment::getVolunteerId, volunteerId);
        Enrollment e = enrollmentMapper.selectOne(query);

        if (e == null) {
            throw new RuntimeException("未找到报名记录");
        }

        // 如果已经签到了，严禁取消
        if (e.getSignInTime() != null) {
            throw new RuntimeException("您已签到参与活动，无法取消报名");
        }

        // 执行取消
        boolean success = cancelEnrollment(activityId, volunteerId);
        return success ? "已取消报名" : "取消失败";
    }

    @Override
    public boolean checkEnrolled(Long activityId, Long volunteerId) {
        LambdaQueryWrapper<Enrollment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Enrollment::getActivityId, activityId)
                .eq(Enrollment::getVolunteerId, volunteerId);
        return enrollmentMapper.selectCount(queryWrapper) > 0;
    }

    @Override
    public List<Map<String, Object>> getActivityEnrollments(Long activityId) {
        // 查询报名表
        LambdaQueryWrapper<Enrollment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Enrollment::getActivityId, activityId);
        wrapper.orderByDesc(Enrollment::getCreateTime);
        List<Enrollment> enrollmentList = enrollmentMapper.selectList(wrapper);

        // 组装详细数据
        List<Map<String, Object>> resultList = new ArrayList<>();
        for (Enrollment enrollment : enrollmentList) {
            Map<String, Object> map = new HashMap<>();

            // 基础报名信息
            map.put("id", enrollment.getId());
            map.put("volunteerId", enrollment.getVolunteerId());
            map.put("auditStatus", enrollment.getAuditStatus());
            map.put("auditRemark", enrollment.getAuditRemark());
            map.put("createTime", enrollment.getCreateTime());

            // 签到与时长信息
            map.put("signInTime", enrollment.getSignInTime());
            map.put("signOutTime", enrollment.getSignOutTime());
            map.put("actualHours", enrollment.getActualHours());
            map.put("rewardStatus", enrollment.getRewardStatus());

            // 关联查询志愿者个人信息
            User user = userMapper.selectById(enrollment.getVolunteerId());
            if (user != null) {
                String name = user.getRealName();
                if (name == null || name.isEmpty()) {
                    name = user.getUsername();
                }
                map.put("volunteerName", name);
                map.put("volunteerPhone", user.getPhone());
                map.put("volunteerAvatar", user.getAvatar());
            } else {
                map.put("volunteerName", "未知用户");
                map.put("volunteerPhone", "无");
            }
            resultList.add(map);
        }
        return resultList;
    }

    @Override
    public String auditEnrollment(Long id, Integer status, String remark) {
        Enrollment enrollment = enrollmentMapper.selectById(id);
        if (enrollment == null) {
            throw new RuntimeException("记录不存在");
        }

        enrollment.setAuditStatus(status);
        enrollment.setAuditRemark(remark);
        enrollmentMapper.updateById(enrollment);

        // Notify volunteer of audit result
        Activity activity = activityMapper.selectById(enrollment.getActivityId());
        String activityName = activity != null ? activity.getTitle() : "未知活动";
        String resultText = status == 1 ? "已通过" : "被拒绝";
        notificationService.sendNotification(
                enrollment.getVolunteerId(),
                "报名审核结果",
                "您报名的活动「" + activityName + "」" + resultText,
                "ENROLL_RESULT",
                enrollment.getActivityId()
        );

        // If approved and activity is in progress, remind volunteer to check in
        if (status == 1 && activity != null) {
            LocalDateTime now = LocalDateTime.now();
            boolean isInProgress = (activity.getActivityStartTime() != null && now.isAfter(activity.getActivityStartTime()))
                    && (activity.getActivityEndTime() == null || now.isBefore(activity.getActivityEndTime()));
            if (isInProgress) {
                notificationService.sendNotification(
                        enrollment.getVolunteerId(),
                        "签到提醒",
                        "您报名的活动「" + activityName + "」正在进行中，请及时签到",
                        "ENROLL_RESULT",
                        enrollment.getActivityId()
                );
            }
        }

        return "审核操作成功";
    }

    @Override
    public String checkIn(Long id) {
        Enrollment e = enrollmentMapper.selectById(id);
        if (e == null) {
            throw new RuntimeException("记录不存在");
        }

        // Check audit status: only approved volunteers can check in
        if (e.getAuditStatus() != 1) {
            throw new RuntimeException("报名尚未通过审核，无法签到");
        }

        // Check activity time: can only check in during activity period
        Activity activity = activityMapper.selectById(e.getActivityId());
        if (activity != null) {
            LocalDateTime now = LocalDateTime.now();
            if (activity.getActivityStartTime() != null && now.isBefore(activity.getActivityStartTime())) {
                throw new RuntimeException("活动尚未开始，无法签到");
            }
            if (activity.getActivityEndTime() != null && now.isAfter(activity.getActivityEndTime())) {
                throw new RuntimeException("活动已结束，无法签到");
            }
        }

        // Set check-in time
        e.setSignInTime(LocalDateTime.now());

        enrollmentMapper.updateById(e);
        return "签到成功！";
    }

    @Override
    public String checkOut(Long id) {
        Enrollment e = enrollmentMapper.selectById(id);
        if (e == null || e.getSignInTime() == null) {
            throw new RuntimeException("您尚未签到，无法签退");
        }

        e.setSignOutTime(LocalDateTime.now());

        // 计算时长（单位：小时，保留1位小数）
        long minutes = Duration.between(e.getSignInTime(), e.getSignOutTime()).toMinutes();
        double hours = Math.round((minutes / 60.0) * 10.0) / 10.0;

        if (hours < 0) hours = 0;

        e.setActualHours(BigDecimal.valueOf(hours));
        enrollmentMapper.updateById(e);

        return "签退成功！本次服务时长：" + hours + "小时";
    }

    @Override
    public String updateHours(Long id, Double hours) {
        Enrollment e = enrollmentMapper.selectById(id);
        if (e == null) {
            throw new RuntimeException("记录不存在");
        }

        e.setActualHours(BigDecimal.valueOf(hours));
        enrollmentMapper.updateById(e);

        return "时长已修正";
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String confirmHours(Long id) {
        // 查报名记录
        Enrollment e = enrollmentMapper.selectById(id);
        if (e == null) {
            throw new RuntimeException("记录不存在");
        }
        if (e.getRewardStatus() != null && e.getRewardStatus() == 1) {
            throw new RuntimeException("已发放过");
        }

        // 查活动信息
        Activity act = activityMapper.selectById(e.getActivityId());
        if (act == null) {
            throw new RuntimeException("活动异常");
        }

        // 准备数据
        BigDecimal actualHours = e.getActualHours();
        if (actualHours == null || actualHours.doubleValue() <= 0) {
            throw new RuntimeException("时长无效");
        }

        BigDecimal estimatedHours = act.getEstimatedHours();
        Integer maxPoints = act.getRewardPoints();

        // 计算积分
        int pointsToAdd = 0;
        if (maxPoints != null && maxPoints > 0) {
            double actual = actualHours.doubleValue();
            double estimated = (estimatedHours != null) ? estimatedHours.doubleValue() : 0.0;

            if (estimated == 0 || actual >= estimated) {
                pointsToAdd = maxPoints;
            } else {
                pointsToAdd = (int) ((actual / estimated) * maxPoints);
            }
        }

        // 更新用户（时长和积分）
        User user = userMapper.selectById(e.getVolunteerId());
        if (user != null) {
            // 加时长
            BigDecimal oldHours = (user.getTotalHours() == null) ? BigDecimal.ZERO : user.getTotalHours();
            user.setTotalHours(oldHours.add(actualHours));

            // 加可用积分
            int oldPoints = (user.getPoints() == null) ? 0 : user.getPoints();
            user.setPoints(oldPoints + pointsToAdd);

            // 修复：同时更新累计积分
            int oldTotalPoints = (user.getTotalPoints() == null) ? 0 : user.getTotalPoints();
            user.setTotalPoints(oldTotalPoints + pointsToAdd);

            userMapper.updateById(user);
        }

        // 记流水
        if (serviceRecordMapper != null) {
            ServiceRecord r = new ServiceRecord();
            r.setVolunteerId(e.getVolunteerId());
            r.setActivityId(e.getActivityId());
            r.setServiceHours(actualHours);
            r.setServiceDate(LocalDate.now());
            r.setRecordType(1);
            r.setAuditStatus(1);
            r.setAuditor("系统");
            r.setRemark("积分+" + pointsToAdd);
            r.setCreateTime(LocalDateTime.now());
            serviceRecordMapper.insert(r);
        }

        // 标记为已发放
        e.setRewardStatus(1);
        enrollmentMapper.updateById(e);

        // 通知志愿者时长已结算
        notificationService.sendNotification(
                e.getVolunteerId(),
                "服务时长已结算",
                "活动「" + act.getTitle() + "」结算完成：时长+" + actualHours + "小时，积分+" + pointsToAdd,
                "HOURS_SETTLED",
                e.getActivityId()
        );

        // 检查并颁发勋章 + 更新成长等级
        badgeService.checkAndAwardBadges(e.getVolunteerId());
        badgeService.updateUserLevel(e.getVolunteerId());

        // 自动生成服务证书
        certificateService.checkAndGenerateCertificate(id);

        return "结算完成！时长+" + actualHours + "，积分+" + pointsToAdd;
    }
}
