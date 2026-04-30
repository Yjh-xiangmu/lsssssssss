package com.volunteer.volunteersystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.volunteer.volunteersystem.Entity.*;
import com.volunteer.volunteersystem.mapper.BadgeMapper;
import com.volunteer.volunteersystem.mapper.EnrollmentMapper;
import com.volunteer.volunteersystem.mapper.ActivityMapper;
import com.volunteer.volunteersystem.mapper.UserBadgeMapper;
import com.volunteer.volunteersystem.mapper.UserMapper;
import com.volunteer.volunteersystem.service.BadgeService;
import com.volunteer.volunteersystem.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 勋章与成长体系服务实现
 */
@Service
public class BadgeServiceImpl implements BadgeService {

    @Autowired
    private BadgeMapper badgeMapper;

    @Autowired
    private UserBadgeMapper userBadgeMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private EnrollmentMapper enrollmentMapper;

    @Autowired
    private ActivityMapper activityMapper;

    @Autowired
    private NotificationService notificationService;

    // 成长等级阈值（小时）
    private static final int[] LEVEL_HOURS = {0, 50, 100, 200, 500};
    private static final String[] LEVEL_NAMES = {"青铜", "白银", "黄金", "铂金", "钻石"};

    @Override
    public List<Badge> getAllBadges() {
        LambdaQueryWrapper<Badge> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Badge::getStatus, 1)
                .orderByAsc(Badge::getSortOrder);
        return badgeMapper.selectList(wrapper);
    }

    @Override
    public List<Map<String, Object>> getUserBadges(Long userId) {
        // 查询用户已获得的勋章ID
        List<UserBadge> userBadges = userBadgeMapper.selectList(
                new LambdaQueryWrapper<UserBadge>().eq(UserBadge::getUserId, userId));
        Set<Integer> earnedBadgeIds = userBadges.stream()
                .map(UserBadge::getBadgeId)
                .collect(Collectors.toSet());

        // 查询所有勋章定义，标记已获得
        List<Badge> allBadges = getAllBadges();
        return allBadges.stream()
                .filter(b -> earnedBadgeIds.contains(b.getId()))
                .map(b -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", b.getId());
                    map.put("name", b.getName());
                    map.put("description", b.getDescription());
                    map.put("icon", b.getIcon());
                    map.put("level", b.getLevel());
                    map.put("conditionType", b.getConditionType());
                    map.put("conditionValue", b.getConditionValue());
                    // 查找获得时间
                    userBadges.stream()
                            .filter(ub -> ub.getBadgeId().equals(b.getId()))
                            .findFirst()
                            .ifPresent(ub -> map.put("earnTime", ub.getEarnTime()));
                    return map;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> getAllBadgesWithStatus(Long userId) {
        // 查询用户已获得的勋章ID
        List<UserBadge> userBadges = userBadgeMapper.selectList(
                new LambdaQueryWrapper<UserBadge>().eq(UserBadge::getUserId, userId));
        Set<Integer> earnedBadgeIds = userBadges.stream()
                .map(UserBadge::getBadgeId)
                .collect(Collectors.toSet());

        // 查询所有勋章定义，标记是否已获得
        List<Badge> allBadges = getAllBadges();
        return allBadges.stream().map(b -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", b.getId());
            map.put("name", b.getName());
            map.put("description", b.getDescription());
            map.put("icon", b.getIcon());
            map.put("level", b.getLevel());
            map.put("conditionType", b.getConditionType());
            map.put("conditionValue", b.getConditionValue());
            map.put("earned", earnedBadgeIds.contains(b.getId()));
            userBadges.stream()
                    .filter(ub -> ub.getBadgeId().equals(b.getId()))
                    .findFirst()
                    .ifPresent(ub -> map.put("earnTime", ub.getEarnTime()));
            return map;
        }).collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getUserProgress(Long userId) {
        Map<String, Object> result = new HashMap<>();
        User user = userMapper.selectById(userId);
        if (user == null) return result;

        BigDecimal totalHours = user.getTotalHours() != null ? user.getTotalHours() : BigDecimal.ZERO;
        double hours = totalHours.doubleValue();

        // 计算当前等级
        int currentLevel = 1;
        for (int i = LEVEL_HOURS.length - 1; i >= 0; i--) {
            if (hours >= LEVEL_HOURS[i]) {
                currentLevel = i + 1;
                break;
            }
        }

        result.put("currentLevel", currentLevel);
        result.put("currentLevelName", LEVEL_NAMES[currentLevel - 1]);
        result.put("totalHours", hours);

        // 计算下一等级进度
        if (currentLevel < LEVEL_NAMES.length) {
            double currentThreshold = LEVEL_HOURS[currentLevel - 1];
            double nextThreshold = LEVEL_HOURS[currentLevel];
            double progress = (hours - currentThreshold) / (nextThreshold - currentThreshold) * 100;
            result.put("nextLevel", currentLevel + 1);
            result.put("nextLevelName", LEVEL_NAMES[currentLevel]);
            result.put("nextLevelHours", nextThreshold);
            result.put("progress", Math.min(100, Math.max(0, progress)));
        } else {
            result.put("nextLevel", currentLevel);
            result.put("nextLevelName", "已满级");
            result.put("nextLevelHours", hours);
            result.put("progress", 100);
        }

        // 勋章统计
        long earnedCount = userBadgeMapper.selectCount(
                new LambdaQueryWrapper<UserBadge>().eq(UserBadge::getUserId, userId));
        long totalCount = badgeMapper.selectCount(
                new LambdaQueryWrapper<Badge>().eq(Badge::getStatus, 1));
        result.put("earnedBadgeCount", earnedCount);
        result.put("totalBadgeCount", totalCount);

        return result;
    }

    @Override
    public List<Badge> checkAndAwardBadges(Long userId) {
        List<Badge> newBadges = new ArrayList<>();

        // 获取所有启用的勋章
        List<Badge> allBadges = getAllBadges();

        // 获取用户已获得的勋章ID
        List<UserBadge> userBadges = userBadgeMapper.selectList(
                new LambdaQueryWrapper<UserBadge>().eq(UserBadge::getUserId, userId));
        Set<Integer> earnedBadgeIds = userBadges.stream()
                .map(UserBadge::getBadgeId)
                .collect(Collectors.toSet());

        User user = userMapper.selectById(userId);
        if (user == null) return newBadges;

        for (Badge badge : allBadges) {
            // 跳过已获得的勋章
            if (earnedBadgeIds.contains(badge.getId())) continue;

            boolean qualified = checkCondition(userId, user, badge);
            if (qualified) {
                // 颁发勋章
                UserBadge ub = new UserBadge();
                ub.setUserId(userId);
                ub.setBadgeId(badge.getId());
                ub.setEarnTime(LocalDateTime.now());
                userBadgeMapper.insert(ub);
                newBadges.add(badge);

                // 发送通知
                notificationService.sendNotification(
                        userId,
                        "🎉 获得新勋章",
                        "恭喜您获得「" + badge.getName() + "」勋章！" + badge.getDescription(),
                        "BADGE_EARNED",
                        Long.valueOf(badge.getId())
                );
            }
        }

        return newBadges;
    }

    /**
     * 检查用户是否满足勋章解锁条件
     */
    private boolean checkCondition(Long userId, User user, Badge badge) {
        String type = badge.getConditionType();
        int value = badge.getConditionValue();

        switch (type) {
            case "FIRST_SERVICE":
                // 是否有审核通过的服务记录
                long serviceCount = enrollmentMapper.selectCount(
                        new LambdaQueryWrapper<Enrollment>()
                                .eq(Enrollment::getVolunteerId, userId)
                                .eq(Enrollment::getRewardStatus, 1));
                return serviceCount >= value;

            case "HOURS_100":
                // 累计服务时长是否达标
                BigDecimal totalHours = user.getTotalHours() != null ? user.getTotalHours() : BigDecimal.ZERO;
                return totalHours.doubleValue() >= value;

            case "ACTIVITY_10":
                // 参与活动次数是否达标
                long activityCount = enrollmentMapper.selectCount(
                        new LambdaQueryWrapper<Enrollment>()
                                .eq(Enrollment::getVolunteerId, userId)
                                .in(Enrollment::getAuditStatus, Arrays.asList(1, 3)));
                return activityCount >= value;

            case "CONTINUOUS_3M":
                // 连续N个月每月都有参加活动
                return checkContinuousMonths(userId, value);

            case "ALL_TYPE":
                // 参与的活动类型去重数是否达标
                return checkActivityTypeDiversity(userId, value);

            default:
                return false;
        }
    }

    /**
     * 检查是否连续N个月每月都有参加活动
     */
    private boolean checkContinuousMonths(Long userId, int months) {
        LocalDate now = LocalDate.now();
        for (int i = 0; i < months; i++) {
            LocalDate targetMonth = now.minusMonths(i);
            LocalDate start = targetMonth.withDayOfMonth(1);
            LocalDate end = targetMonth.withDayOfMonth(targetMonth.lengthOfMonth());

            long count = enrollmentMapper.selectCount(
                    new LambdaQueryWrapper<Enrollment>()
                            .eq(Enrollment::getVolunteerId, userId)
                            .in(Enrollment::getAuditStatus, Arrays.asList(1, 3))
                            .ge(Enrollment::getCreateTime, start.atStartOfDay())
                            .le(Enrollment::getCreateTime, end.atTime(23, 59, 59)));
            if (count == 0) return false;
        }
        return true;
    }

    /**
     * 检查参与的活动类型去重数
     */
    private boolean checkActivityTypeDiversity(Long userId, int minTypes) {
        // 查询用户参与的所有活动ID
        List<Enrollment> enrollments = enrollmentMapper.selectList(
                new LambdaQueryWrapper<Enrollment>()
                        .eq(Enrollment::getVolunteerId, userId)
                        .in(Enrollment::getAuditStatus, Arrays.asList(1, 3))
                        .select(Enrollment::getActivityId));
        if (enrollments.isEmpty()) return false;

        List<Long> activityIds = enrollments.stream()
                .map(Enrollment::getActivityId)
                .distinct()
                .collect(Collectors.toList());

        // 查询这些活动的类型并去重统计
        List<Activity> activities = activityMapper.selectList(
                new LambdaQueryWrapper<Activity>()
                        .in(Activity::getId, activityIds)
                        .isNotNull(Activity::getActivityType)
                        .select(Activity::getActivityType));

        long typeCount = activities.stream()
                .map(Activity::getActivityType)
                .filter(Objects::nonNull)
                .distinct()
                .count();

        return typeCount >= minTypes;
    }

    @Override
    public void updateUserLevel(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null || user.getUserType() != 1) return;

        BigDecimal totalHours = user.getTotalHours() != null ? user.getTotalHours() : BigDecimal.ZERO;
        double hours = totalHours.doubleValue();

        // 根据时长计算等级
        int newLevel = 1;
        for (int i = LEVEL_HOURS.length - 1; i >= 0; i--) {
            if (hours >= LEVEL_HOURS[i]) {
                newLevel = i + 1;
                break;
            }
        }

        // 如果等级变化，更新数据库
        if (user.getStarLevel() == null || user.getStarLevel() != newLevel) {
            int oldLevel = user.getStarLevel() != null ? user.getStarLevel() : 1;
            user.setStarLevel(newLevel);
            userMapper.updateById(user);

            // 等级提升时发送通知
            if (newLevel > oldLevel) {
                notificationService.sendNotification(
                        userId,
                        "⬆️ 等级提升",
                        "恭喜您升级为「" + LEVEL_NAMES[newLevel - 1] + "」志愿者！",
                        "LEVEL_UP",
                        userId
                );
            }
        }
    }
}
