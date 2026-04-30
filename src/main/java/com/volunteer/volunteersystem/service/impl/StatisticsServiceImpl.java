package com.volunteer.volunteersystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.volunteer.volunteersystem.Entity.Activity;
import com.volunteer.volunteersystem.Entity.Badge;
import com.volunteer.volunteersystem.Entity.ExchangeRecord;
import com.volunteer.volunteersystem.Entity.User;
import com.volunteer.volunteersystem.Entity.UserBadge;
import com.volunteer.volunteersystem.mapper.ActivityMapper;
import com.volunteer.volunteersystem.mapper.BadgeMapper;
import com.volunteer.volunteersystem.mapper.ExchangeRecordMapper;
import com.volunteer.volunteersystem.mapper.UserBadgeMapper;
import com.volunteer.volunteersystem.mapper.UserMapper;
import com.volunteer.volunteersystem.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据统计服务实现
 */
@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ActivityMapper activityMapper;

    @Autowired
    private ExchangeRecordMapper exchangeRecordMapper;

    @Autowired
    private BadgeMapper badgeMapper;

    @Autowired
    private UserBadgeMapper userBadgeMapper;

    @Override
    public Map<String, Object> getOverview() {
        Map<String, Object> result = new HashMap<>();

        // 志愿者总数
        long volunteerCount = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUserType, 1).eq(User::getStatus, 1));
        result.put("volunteerCount", volunteerCount);

        // 活动总数
        long activityCount = activityMapper.selectCount(new LambdaQueryWrapper<>());
        result.put("activityCount", activityCount);

        // 总服务时长
        List<User> volunteers = userMapper.selectList(
                new LambdaQueryWrapper<User>().eq(User::getUserType, 1));
        BigDecimal totalHours = volunteers.stream()
                .map(User::getTotalHours)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        result.put("totalHours", totalHours);

        // 总积分发放量
        int totalPoints = volunteers.stream()
                .map(User::getTotalPoints)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .sum();
        result.put("totalPoints", totalPoints);

        return result;
    }

    @Override
    public Map<String, Object> getVolunteerTrend() {
        Map<String, Object> result = new HashMap<>();
        List<String> months = new ArrayList<>();
        List<Long> counts = new ArrayList<>();

        LocalDate now = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");

        for (int i = 11; i >= 0; i--) {
            LocalDate targetMonth = now.minusMonths(i);
            String monthStr = targetMonth.format(formatter);
            months.add(monthStr);

            // 统计该月注册的志愿者数量
            LocalDate startOfMonth = targetMonth.withDayOfMonth(1);
            LocalDate endOfMonth = targetMonth.withDayOfMonth(targetMonth.lengthOfMonth());

            long count = userMapper.selectCount(
                    new LambdaQueryWrapper<User>()
                            .eq(User::getUserType, 1)
                            .ge(User::getCreateTime, startOfMonth.atStartOfDay())
                            .le(User::getCreateTime, endOfMonth.atTime(23, 59, 59)));
            counts.add(count);
        }

        result.put("months", months);
        result.put("counts", counts);
        return result;
    }

    @Override
    public Map<String, Object> getActivityTypeDistribution() {
        Map<String, Object> result = new HashMap<>();
        List<Activity> activities = activityMapper.selectList(new LambdaQueryWrapper<>());

        // 按活动类型分组统计
        Map<String, Long> typeCount = activities.stream()
                .filter(a -> a.getActivityType() != null)
                .collect(Collectors.groupingBy(Activity::getActivityType, Collectors.counting()));

        result.put("types", new ArrayList<>(typeCount.keySet()));
        result.put("counts", new ArrayList<>(typeCount.values()));
        return result;
    }

    @Override
    public Map<String, Object> getHoursRanking() {
        Map<String, Object> result = new HashMap<>();
        List<User> volunteers = userMapper.selectList(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUserType, 1)
                        .eq(User::getStatus, 1)
                        .orderByDesc(User::getTotalHours)
                        .last("LIMIT 10"));

        List<String> names = new ArrayList<>();
        List<BigDecimal> hours = new ArrayList<>();
        for (User v : volunteers) {
            names.add(v.getRealName() != null ? v.getRealName() : v.getUsername());
            hours.add(v.getTotalHours() != null ? v.getTotalHours() : BigDecimal.ZERO);
        }

        result.put("names", names);
        result.put("hours", hours);
        return result;
    }

    @Override
    public Map<String, Object> getActivityStatus() {
        Map<String, Object> result = new HashMap<>();
        List<Activity> activities = activityMapper.selectList(new LambdaQueryWrapper<>());

        String[] statusNames = {"草稿", "招募中", "进行中", "已结束", "已取消"};
        long[] statusCounts = new long[5];

        for (Activity a : activities) {
            int status = a.getStatus() != null ? a.getStatus() : 0;
            if (status >= 0 && status <= 4) {
                statusCounts[status]++;
            }
        }

        result.put("statusNames", Arrays.asList(statusNames));
        result.put("statusCounts", Arrays.stream(statusCounts).boxed().collect(Collectors.toList()));
        return result;
    }

    @Override
    public Map<String, Object> getPointsTrend() {
        Map<String, Object> result = new HashMap<>();
        List<String> months = new ArrayList<>();
        List<Integer> points = new ArrayList<>();

        LocalDate now = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");

        for (int i = 11; i >= 0; i--) {
            LocalDate targetMonth = now.minusMonths(i);
            String monthStr = targetMonth.format(formatter);
            months.add(monthStr);

            LocalDate startOfMonth = targetMonth.withDayOfMonth(1);
            LocalDate endOfMonth = targetMonth.withDayOfMonth(targetMonth.lengthOfMonth());

            // 统计该月兑换消耗的积分
            List<ExchangeRecord> records = exchangeRecordMapper.selectList(
                    new LambdaQueryWrapper<ExchangeRecord>()
                            .ge(ExchangeRecord::getCreateTime, startOfMonth.atStartOfDay())
                            .le(ExchangeRecord::getCreateTime, endOfMonth.atTime(23, 59, 59)));
            int monthPoints = records.stream()
                    .map(ExchangeRecord::getTotalPoints)
                    .filter(Objects::nonNull)
                    .mapToInt(Integer::intValue)
                    .sum();
            points.add(monthPoints);
        }

        result.put("months", months);
        result.put("points", points);
        return result;
    }

    @Override
    public Map<String, Object> getCommunityDistribution() {
        Map<String, Object> result = new HashMap<>();
        List<User> volunteers = userMapper.selectList(
                new LambdaQueryWrapper<User>().eq(User::getUserType, 1).isNotNull(User::getCommunity));

        // 按社区分组统计志愿者人数
        Map<String, Long> communityCount = volunteers.stream()
                .filter(v -> v.getCommunity() != null && !v.getCommunity().isEmpty())
                .collect(Collectors.groupingBy(User::getCommunity, Collectors.counting()));

        // 按人数降序排列，取前 10
        List<Map.Entry<String, Long>> sorted = communityCount.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .collect(Collectors.toList());

        result.put("communities", sorted.stream().map(Map.Entry::getKey).collect(Collectors.toList()));
        result.put("counts", sorted.stream().map(Map.Entry::getValue).collect(Collectors.toList()));
        return result;
    }

    @Override
    public Map<String, Object> getBadgeStatistics() {
        Map<String, Object> result = new HashMap<>();

        List<Badge> badges = badgeMapper.selectList(
                new LambdaQueryWrapper<Badge>().eq(Badge::getStatus, 1).orderByAsc(Badge::getSortOrder));

        List<String> badgeNames = new ArrayList<>();
        List<Long> earnCounts = new ArrayList<>();
        List<String> badgeIcons = new ArrayList<>();

        for (Badge badge : badges) {
            badgeNames.add(badge.getName());
            badgeIcons.add(badge.getIcon());

            long count = userBadgeMapper.selectCount(
                    new LambdaQueryWrapper<UserBadge>().eq(UserBadge::getBadgeId, badge.getId()));
            earnCounts.add(count);
        }

        result.put("badgeNames", badgeNames);
        result.put("earnCounts", earnCounts);
        result.put("badgeIcons", badgeIcons);
        return result;
    }
}
