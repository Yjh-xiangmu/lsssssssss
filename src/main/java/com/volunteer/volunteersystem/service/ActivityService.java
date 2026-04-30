package com.volunteer.volunteersystem.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.volunteer.volunteersystem.Entity.Activity;

import java.util.List;
import java.util.Map;

public interface ActivityService {
    /**
     * 分页查询活动列表
     */
    Page<Activity> getActivityList(Integer pageNum, Integer pageSize, String keyword, String activityType, Integer status);

    /**
     * 获取活动详情（含报名人数）
     */
    Activity getActivityDetail(Long id);

    /**
     * 获取活动详情（不含报名人数）
     */
    Activity getActivityById(Long id);

    /**
     * 获取我的活动列表（带报名信息）
     */
    Page<Map<String, Object>> getMyActivities(Long volunteerId, Integer auditStatus, Integer pageNum, Integer pageSize);

    /**
     * 获取组织者的活动列表
     */
    Page<Activity> getOrganizerActivities(Long organizerId, String keyword, Integer status, Integer pageNum, Integer pageSize);

    /**
     * 创建活动
     */
    String createActivity(Activity activity);

    /**
     * 更新活动
     */
    String updateActivity(Activity activity);

    /**
     * 删除活动
     */
    String deleteActivity(Long id);

    /**
     * 发布活动
     */
    String publishActivity(Long id);

    /**
     * 取消活动
     */
    String cancelActivity(Long id);
}
