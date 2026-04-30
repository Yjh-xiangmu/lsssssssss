package com.volunteer.volunteersystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.volunteer.volunteersystem.Entity.Activity;
import com.volunteer.volunteersystem.Entity.Enrollment;
import com.volunteer.volunteersystem.mapper.ActivityMapper;
import com.volunteer.volunteersystem.mapper.EnrollmentMapper;
import com.volunteer.volunteersystem.service.ActivityService;
import com.volunteer.volunteersystem.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class ActivityServiceImpl implements ActivityService {

    @Autowired
    private ActivityMapper activityMapper;

    @Autowired
    private EnrollmentMapper enrollmentMapper;

    @Autowired
    private NotificationService notificationService;

    @Override
    public Page<Activity> getActivityList(Integer pageNum, Integer pageSize, String keyword, String activityType, Integer status) {
        Page<Activity> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Activity> queryWrapper = new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            queryWrapper.and(wrapper -> wrapper.like(Activity::getTitle, keyword).or().like(Activity::getArea, keyword));
        }
        if (activityType != null && !activityType.trim().isEmpty()) {
            queryWrapper.eq(Activity::getActivityType, activityType);
        }

        if (status != null) {
            queryWrapper.eq(Activity::getStatus, status);
        } else {
            // 默认查询：1-招募中、2-进行中、3-已结束
            queryWrapper.in(Activity::getStatus, 1, 2, 3);
        }

        // 按状态排序（招募中→进行中→已结束），同状态按创建时间倒序
        queryWrapper.orderByAsc(Activity::getStatus);
        queryWrapper.orderByDesc(Activity::getCreateTime);

        activityMapper.selectPage(page, queryWrapper);

        // 遍历结果，根据时间更新状态
        for (Activity activity : page.getRecords()) {
            updateActivityStatus(activity);
        }

        // 填充实际报名人数
        fillRealEnrolledCount(page.getRecords());

        return page;
    }

    @Override
    public Activity getActivityDetail(Long id) {
        Activity activity = activityMapper.selectById(id);
        if (activity == null) {
            throw new RuntimeException("活动不存在");
        }
        updateActivityStatus(activity);

        // 查询实际报名人数
        Long count = enrollmentMapper.selectCount(new LambdaQueryWrapper<Enrollment>()
                .eq(Enrollment::getActivityId, id)
                .eq(Enrollment::getAuditStatus, 1));
        activity.setEnrolledCount(count.intValue());

        return activity;
    }

    @Override
    public Activity getActivityById(Long id) {
        Activity activity = activityMapper.selectById(id);
        if (activity != null) {
            updateActivityStatus(activity);
        }
        return activity;
    }

    @Override
    public Page<Map<String, Object>> getMyActivities(Long volunteerId, Integer auditStatus, Integer pageNum, Integer pageSize) {
        // 查询报名记录
        LambdaQueryWrapper<Enrollment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Enrollment::getVolunteerId, volunteerId);
        queryWrapper.orderByDesc(Enrollment::getCreateTime);

        Page<Enrollment> enrollmentPage = new Page<>(pageNum, pageSize);
        enrollmentPage = enrollmentMapper.selectPage(enrollmentPage, queryWrapper);

        // 组装活动信息
        List<Map<String, Object>> resultList = enrollmentPage.getRecords().stream()
                .map(enrollment -> {
                    Activity activity = activityMapper.selectById(enrollment.getActivityId());
                    if (activity == null) return null;

                    updateActivityStatus(activity);

                    // 免审核逻辑
                    if ((activity.getNeedAudit() == null || activity.getNeedAudit() == 0)
                            && enrollment.getAuditStatus() == 0) {
                        enrollment.setAuditStatus(1);
                    }

                    Map<String, Object> map = new HashMap<>();
                    map.put("enrollment", enrollment);
                    map.put("activity", activity);
                    return map;
                })
                .filter(Objects::nonNull)
                .filter(map -> {
                    if (auditStatus == null) return true;
                    Enrollment e = (Enrollment) map.get("enrollment");
                    return e.getAuditStatus().equals(auditStatus);
                })
                .collect(Collectors.toList());

        Page<Map<String, Object>> resultPage = new Page<>(pageNum, pageSize);
        resultPage.setRecords(resultList);
        resultPage.setTotal(enrollmentPage.getTotal());
        resultPage.setPages(enrollmentPage.getPages());

        return resultPage;
    }

    @Override
    public Page<Activity> getOrganizerActivities(Long organizerId, String keyword, Integer status, Integer pageNum, Integer pageSize) {
        Page<Activity> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Activity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Activity::getOrganizerId, organizerId);
        if (keyword != null && !keyword.trim().isEmpty()) {
            queryWrapper.like(Activity::getTitle, keyword);
        }
        if (status != null) {
            queryWrapper.eq(Activity::getStatus, status);
        }
        queryWrapper.orderByDesc(Activity::getCreateTime);

        page = activityMapper.selectPage(page, queryWrapper);
        fillRealEnrolledCount(page.getRecords());
        for (Activity act : page.getRecords()) {
            updateActivityStatus(act);
        }
        return page;
    }

    @Override
    public String createActivity(Activity activity) {
        int result = activityMapper.insert(activity);
        return result > 0 ? "创建成功" : "创建失败";
    }

    @Override
    public String updateActivity(Activity activity) {
        int result = activityMapper.updateById(activity);
        return result > 0 ? "更新成功" : "更新失败";
    }

    @Override
    public String deleteActivity(Long id) {
        int result = activityMapper.deleteById(id);
        return result > 0 ? "删除成功" : "删除失败";
    }

    @Override
    public String publishActivity(Long id) {
        Activity activity = activityMapper.selectById(id);
        if (activity == null) {
            throw new RuntimeException("活动不存在");
        }
        activity.setStatus(1);
        activityMapper.updateById(activity);
        return "发布成功";
    }

    @Override
    public String cancelActivity(Long id) {
        Activity activity = activityMapper.selectById(id);
        if (activity == null) {
            throw new RuntimeException("活动不存在");
        }
        if (activity.getStatus() != 1 && activity.getStatus() != 2) {
            throw new RuntimeException("无法取消");
        }
        activity.setStatus(4);
        activityMapper.updateById(activity);

        // 通知所有已报名的志愿者活动已取消
        LambdaQueryWrapper<Enrollment> enrollWrapper = new LambdaQueryWrapper<>();
        enrollWrapper.eq(Enrollment::getActivityId, id);
        List<Enrollment> enrollments = enrollmentMapper.selectList(enrollWrapper);
        for (Enrollment enrollment : enrollments) {
            notificationService.sendNotification(
                    enrollment.getVolunteerId(),
                    "活动已取消",
                    "活动「" + activity.getTitle() + "」已被组织者取消",
                    "ACTIVITY_CANCELLED",
                    id
            );
        }

        return "活动已取消";
    }

    /**
     * 根据当前时间，自动修正活动状态
     */
    private void updateActivityStatus(Activity activity) {
        if (activity == null || activity.getStatus() == 0 || activity.getStatus() == 4) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        int newStatus = activity.getStatus();

        if (activity.getActivityEndTime() != null && now.isAfter(activity.getActivityEndTime())) {
            newStatus = 3;
        } else if (activity.getActivityStartTime() != null && now.isAfter(activity.getActivityStartTime())) {
            newStatus = 2;
        }

        if (newStatus != activity.getStatus()) {
            activity.setStatus(newStatus);
        }
    }

    /**
     * 填充实际报名人数
     */
    private void fillRealEnrolledCount(List<Activity> activities) {
        if (activities == null || activities.isEmpty()) return;
        for (Activity activity : activities) {
            try {
                Long count = enrollmentMapper.selectCount(new LambdaQueryWrapper<Enrollment>()
                        .eq(Enrollment::getActivityId, activity.getId())
                        .eq(Enrollment::getAuditStatus, 1));
                activity.setEnrolledCount(count.intValue());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
