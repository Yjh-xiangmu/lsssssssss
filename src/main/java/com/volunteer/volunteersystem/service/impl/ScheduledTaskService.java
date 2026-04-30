package com.volunteer.volunteersystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.volunteer.volunteersystem.Entity.*;
import com.volunteer.volunteersystem.mapper.*;
import com.volunteer.volunteersystem.service.CertificateService;
import com.volunteer.volunteersystem.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class ScheduledTaskService {

    private static final Logger log = LoggerFactory.getLogger(ScheduledTaskService.class);

    @Autowired
    private ActivityMapper activityMapper;

    @Autowired
    private EnrollmentMapper enrollmentMapper;

    @Autowired
    private MakeupRecordMapper makeupRecordMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private CertificateService certificateService;

    @Scheduled(cron = "${scheduled.activity-status-check}")
    public void updateActivityStatus() {
        log.info("[定时任务] 开始更新活动状态...");
        LocalDateTime now = LocalDateTime.now();

        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Activity::getStatus, 1, 2);
        List<Activity> activities = activityMapper.selectList(wrapper);

        int updated = 0;
        for (Activity activity : activities) {
            int newStatus = activity.getStatus();

            if (activity.getActivityEndTime() != null && now.isAfter(activity.getActivityEndTime())) {
                newStatus = 3;
            } else if (activity.getActivityStartTime() != null && now.isAfter(activity.getActivityStartTime())) {
                newStatus = 2;
            }

            if (newStatus != activity.getStatus()) {
                activity.setStatus(newStatus);
                activityMapper.updateById(activity);
                updated++;

                if (newStatus == 3) {
                    notifyActivityEnd(activity);
                } else if (newStatus == 2) {
                    notifyActivityStart(activity);
                }
            }
        }
        log.info("[定时任务] 活动状态更新完成，共更新 {} 条", updated);
    }

    @Scheduled(cron = "${scheduled.activity-start-remind}")
    public void remindActivityStart() {
        log.info("[定时任务] 活动开始提醒...");
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = LocalDate.now().atTime(LocalTime.MAX);

        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Activity::getStatus, 2)
                .ge(Activity::getActivityStartTime, todayStart)
                .le(Activity::getActivityStartTime, todayEnd);
        List<Activity> activities = activityMapper.selectList(wrapper);

        for (Activity activity : activities) {
            LambdaQueryWrapper<Enrollment> enrollWrapper = new LambdaQueryWrapper<>();
            enrollWrapper.eq(Enrollment::getActivityId, activity.getId())
                    .eq(Enrollment::getAuditStatus, 1);
            List<Enrollment> enrollments = enrollmentMapper.selectList(enrollWrapper);

            for (Enrollment enrollment : enrollments) {
                notificationService.sendNotification(
                        enrollment.getVolunteerId(),
                        "活动即将开始",
                        "您报名的活动「" + activity.getTitle() + "」将于今天开始，请准时参加！",
                        "ACTIVITY_START_REMIND",
                        activity.getId()
                );
            }
        }
        log.info("[定时任务] 活动开始提醒完成，共处理 {} 个活动", activities.size());
    }

    @Scheduled(cron = "${scheduled.activity-end-remind}")
    public void remindActivityEnd() {
        log.info("[定时任务] 活动结束提醒（组织者确认时长）...");
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = LocalDate.now().atTime(LocalTime.MAX);

        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Activity::getStatus, 3)
                .ge(Activity::getActivityEndTime, todayStart)
                .le(Activity::getActivityEndTime, todayEnd);
        List<Activity> activities = activityMapper.selectList(wrapper);

        for (Activity activity : activities) {
            if (activity.getOrganizerId() != null) {
                LambdaQueryWrapper<Enrollment> enrollWrapper = new LambdaQueryWrapper<>();
                enrollWrapper.eq(Enrollment::getActivityId, activity.getId())
                        .eq(Enrollment::getAuditStatus, 1)
                        .isNull(Enrollment::getSignOutTime);
                long pendingCount = enrollmentMapper.selectCount(enrollWrapper);

                if (pendingCount > 0) {
                    notificationService.sendNotification(
                            activity.getOrganizerId(),
                            "活动已结束，请确认时长",
                            "活动「" + activity.getTitle() + "」已结束，还有 " + pendingCount + " 名志愿者未签退/确认时长，请及时处理。",
                            "ACTIVITY_END_REMIND",
                            activity.getId()
                    );
                }
            }
        }
        log.info("[定时任务] 活动结束提醒完成，共处理 {} 个活动", activities.size());
    }

    @Scheduled(cron = "${scheduled.pending-audit-remind}")
    public void remindPendingAudit() {
        log.info("[定时任务] 待审核提醒...");
        LocalDateTime threshold = LocalDateTime.now().minusHours(24);

        LambdaQueryWrapper<Enrollment> enrollWrapper = new LambdaQueryWrapper<>();
        enrollWrapper.eq(Enrollment::getAuditStatus, 0)
                .le(Enrollment::getCreateTime, threshold);
        List<Enrollment> pendingEnrollments = enrollmentMapper.selectList(enrollWrapper);

        for (Enrollment enrollment : pendingEnrollments) {
            Activity activity = activityMapper.selectById(enrollment.getActivityId());
            if (activity != null && activity.getOrganizerId() != null) {
                User volunteer = userMapper.selectById(enrollment.getVolunteerId());
                String volunteerName = volunteer != null ? volunteer.getRealName() : "志愿者";
                notificationService.sendNotification(
                        activity.getOrganizerId(),
                        "待审核报名提醒",
                        volunteerName + " 报名活动「" + activity.getTitle() + "」已超过24小时未审核，请及时处理。",
                        "PENDING_AUDIT_REMIND",
                        activity.getId()
                );
            }
        }

        LambdaQueryWrapper<MakeupRecord> makeupWrapper = new LambdaQueryWrapper<>();
        makeupWrapper.eq(MakeupRecord::getAuditStatus, 0)
                .le(MakeupRecord::getCreateTime, threshold);
        List<MakeupRecord> pendingMakeups = makeupRecordMapper.selectList(makeupWrapper);

        for (MakeupRecord makeup : pendingMakeups) {
            Activity activity = activityMapper.selectById(makeup.getActivityId());
            if (activity != null && activity.getOrganizerId() != null) {
                User volunteer = userMapper.selectById(makeup.getVolunteerId());
                String volunteerName = volunteer != null ? volunteer.getRealName() : "志愿者";
                notificationService.sendNotification(
                        activity.getOrganizerId(),
                        "待审核补录提醒",
                        volunteerName + " 的补录申请（活动「" + activity.getTitle() + "」）已超过24小时未审核，请及时处理。",
                        "PENDING_AUDIT_REMIND",
                        activity.getId()
                );
            }
        }

        log.info("[定时任务] 待审核提醒完成，报名 {} 条，补录 {} 条", pendingEnrollments.size(), pendingMakeups.size());
    }

    @Scheduled(cron = "${scheduled.certificate-remind}")
    public void remindCertificateAvailable() {
        log.info("[定时任务] 证书可领取提醒...");
        LambdaQueryWrapper<Enrollment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Enrollment::getRewardStatus, 1)
                .isNotNull(Enrollment::getActualHours)
                .gt(Enrollment::getActualHours, 0);
        List<Enrollment> settledEnrollments = enrollmentMapper.selectList(wrapper);

        int reminded = 0;
        for (Enrollment enrollment : settledEnrollments) {
            boolean hasCert = certificateService.hasCertificate(enrollment.getId());
            if (!hasCert) {
                Activity activity = activityMapper.selectById(enrollment.getActivityId());
                if (activity != null) {
                    notificationService.sendNotification(
                            enrollment.getVolunteerId(),
                            "服务证书可领取",
                            "您在活动「" + activity.getTitle() + "」中的服务时长已结算，可前往生成服务证书！",
                            "CERTIFICATE_AVAILABLE",
                            enrollment.getActivityId()
                    );
                    reminded++;
                }
            }
        }
        log.info("[定时任务] 证书可领取提醒完成，共提醒 {} 名志愿者", reminded);
    }

    private void notifyActivityStart(Activity activity) {
        LambdaQueryWrapper<Enrollment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Enrollment::getActivityId, activity.getId())
                .eq(Enrollment::getAuditStatus, 1);
        List<Enrollment> enrollments = enrollmentMapper.selectList(wrapper);

        for (Enrollment enrollment : enrollments) {
            notificationService.sendNotification(
                    enrollment.getVolunteerId(),
                    "活动已开始",
                    "活动「" + activity.getTitle() + "」已正式开始！",
                    "ACTIVITY_START_REMIND",
                    activity.getId()
            );
        }
    }

    private void notifyActivityEnd(Activity activity) {
        if (activity.getOrganizerId() != null) {
            notificationService.sendNotification(
                    activity.getOrganizerId(),
                    "活动已结束",
                    "活动「" + activity.getTitle() + "」已结束，请及时确认志愿者服务时长。",
                    "ACTIVITY_END_REMIND",
                    activity.getId()
            );
        }
    }
}
