package com.volunteer.volunteersystem.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.volunteer.volunteersystem.Entity.Notification;
import com.volunteer.volunteersystem.common.Result;
import com.volunteer.volunteersystem.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 消息通知控制器
 */
@Tag(name = "消息通知", description = "站内消息通知：未读数、消息列表、标记已读等接口")
@RestController
@RequestMapping("/api/notification")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @Operation(summary = "获取未读消息数", description = "获取当前用户的未读消息数量")
    @GetMapping("/unread-count")
    public Result<Map<String, Object>> getUnreadCount(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        long count = notificationService.getUnreadCount(userId);
        Map<String, Object> data = new HashMap<>();
        data.put("unreadCount", count);
        return Result.success(data);
    }

    @Operation(summary = "获取消息列表", description = "分页获取当前用户的消息通知列表，按时间倒序")
    @GetMapping("/list")
    public Result<Page<Notification>> getNotificationList(
            @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页条数", example = "10") @RequestParam(defaultValue = "10") Integer pageSize,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        return Result.success(notificationService.getNotificationList(userId, pageNum, pageSize));
    }

    @Operation(summary = "标记消息已读", description = "将指定消息标记为已读")
    @PutMapping("/read/{id}")
    public Result<String> markAsRead(
            @Parameter(description = "通知ID", required = true, example = "1") @PathVariable Long id,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        boolean success = notificationService.markAsRead(id, userId);
        return success ? Result.success("已标记为已读") : Result.error("操作失败");
    }

    @Operation(summary = "全部标记已读", description = "将当前用户所有未读消息标记为已读")
    @PutMapping("/read-all")
    public Result<String> markAllAsRead(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        notificationService.markAllAsRead(userId);
        return Result.success("全部已读");
    }
}
