package com.volunteer.volunteersystem.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.volunteer.volunteersystem.Entity.Notification;

public interface NotificationService {

    /**
     * 获取用户未读消息数量
     */
    long getUnreadCount(Long userId);

    /**
     * 分页获取用户消息列表（按时间倒序）
     */
    Page<Notification> getNotificationList(Long userId, Integer pageNum, Integer pageSize);

    /**
     * 标记单条消息为已读
     */
    boolean markAsRead(Long notificationId, Long userId);

    /**
     * 标记用户所有消息为已读
     */
    boolean markAllAsRead(Long userId);

    /**
     * 发送通知（核心方法，供其他 Service 调用）
     */
    void sendNotification(Long userId, String title, String content, String type, Long relatedId);
}
