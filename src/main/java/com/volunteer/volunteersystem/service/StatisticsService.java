package com.volunteer.volunteersystem.service;

import java.util.List;
import java.util.Map;

/**
 * 数据统计服务接口
 */
public interface StatisticsService {

    /**
     * 总览数据
     */
    Map<String, Object> getOverview();

    /**
     * 志愿者增长趋势（按月，近12个月）
     */
    Map<String, Object> getVolunteerTrend();

    /**
     * 活动类型分布
     */
    Map<String, Object> getActivityTypeDistribution();

    /**
     * 服务时长排行榜（Top 10）
     */
    Map<String, Object> getHoursRanking();

    /**
     * 活动状态统计
     */
    Map<String, Object> getActivityStatus();

    /**
     * 积分兑换趋势（按月，近12个月）
     */
    Map<String, Object> getPointsTrend();

    /**
     * 社区志愿服务分布
     */
    Map<String, Object> getCommunityDistribution();

    /**
     * 勋章获得统计
     */
    Map<String, Object> getBadgeStatistics();
}
