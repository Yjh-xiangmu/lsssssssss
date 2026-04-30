package com.volunteer.volunteersystem.service;

import com.volunteer.volunteersystem.Entity.Badge;
import com.volunteer.volunteersystem.Entity.UserBadge;

import java.util.List;
import java.util.Map;

/**
 * 勋章与成长体系服务接口
 */
public interface BadgeService {

    /**
     * 获取所有启用的勋章定义
     */
    List<Badge> getAllBadges();

    /**
     * 获取用户已获得的勋章列表（含勋章详情）
     */
    List<Map<String, Object>> getUserBadges(Long userId);

    /**
     * 获取所有勋章定义（含用户是否已获得标记）
     */
    List<Map<String, Object>> getAllBadgesWithStatus(Long userId);

    /**
     * 获取用户成长进度
     */
    Map<String, Object> getUserProgress(Long userId);

    /**
     * 检查并颁发用户满足条件的勋章（核心方法）
     * 返回新获得的勋章列表
     */
    List<Badge> checkAndAwardBadges(Long userId);

    /**
     * 根据服务时长更新用户成长等级（starLevel）
     */
    void updateUserLevel(Long userId);
}
