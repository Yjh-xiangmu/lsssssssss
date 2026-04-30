package com.volunteer.volunteersystem.controller;

import com.volunteer.volunteersystem.common.Result;
import com.volunteer.volunteersystem.service.StatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 数据统计控制器
 */
@Tag(name = "数据统计", description = "管理员数据统计与大屏展示接口")
@RestController
@RequestMapping("/api/admin/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @Operation(summary = "总览数据", description = "获取系统全局统计数据：志愿者数、活动数、服务时长、积分发放量")
    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview() {
        return Result.success(statisticsService.getOverview());
    }

    @Operation(summary = "志愿者增长趋势", description = "按月统计近12个月志愿者注册数量")
    @GetMapping("/volunteer-trend")
    public Result<Map<String, Object>> getVolunteerTrend() {
        return Result.success(statisticsService.getVolunteerTrend());
    }

    @Operation(summary = "活动类型分布", description = "统计各活动类型的数量分布")
    @GetMapping("/activity-type-distribution")
    public Result<Map<String, Object>> getActivityTypeDistribution() {
        return Result.success(statisticsService.getActivityTypeDistribution());
    }

    @Operation(summary = "服务时长排行榜", description = "获取服务时长排名前10的志愿者")
    @GetMapping("/hours-ranking")
    public Result<Map<String, Object>> getHoursRanking() {
        return Result.success(statisticsService.getHoursRanking());
    }

    @Operation(summary = "活动状态统计", description = "统计各状态的活动数量")
    @GetMapping("/activity-status")
    public Result<Map<String, Object>> getActivityStatus() {
        return Result.success(statisticsService.getActivityStatus());
    }

    @Operation(summary = "积分兑换趋势", description = "按月统计近12个月积分兑换消耗量")
    @GetMapping("/points-trend")
    public Result<Map<String, Object>> getPointsTrend() {
        return Result.success(statisticsService.getPointsTrend());
    }

    @Operation(summary = "社区志愿服务分布", description = "统计各社区的志愿者人数分布")
    @GetMapping("/community-distribution")
    public Result<Map<String, Object>> getCommunityDistribution() {
        return Result.success(statisticsService.getCommunityDistribution());
    }

    @Operation(summary = "勋章获得统计", description = "统计各勋章的获得人数")
    @GetMapping("/badge-statistics")
    public Result<Map<String, Object>> getBadgeStatistics() {
        return Result.success(statisticsService.getBadgeStatistics());
    }
}
