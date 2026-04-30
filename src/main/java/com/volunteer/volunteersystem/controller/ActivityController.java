package com.volunteer.volunteersystem.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.volunteer.volunteersystem.Entity.Activity;
import com.volunteer.volunteersystem.Entity.ActivityType;
import com.volunteer.volunteersystem.common.Result;
import com.volunteer.volunteersystem.service.ActivityService;
import com.volunteer.volunteersystem.service.ActivityTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "活动管理", description = "活动创建、查询、发布、取消等接口")
@RestController
@RequestMapping("/api/activity")
public class ActivityController {

    @Autowired
    private ActivityService activityService;

    @Autowired
    private ActivityTypeService activityTypeService;

    /**
     * 获取活动类型列表（启用的）
     */
    @Operation(summary = "获取活动类型列表", description = "获取所有启用的活动类型")
    @GetMapping("/type-list")
    public Result<List<ActivityType>> getTypeList() {
        return Result.success(activityTypeService.getActiveTypeList());
    }

    /**
     * 分页查询活动列表（志愿者端）
     */
    @Operation(summary = "分页查询活动列表", description = "志愿者端分页查询活动，支持关键词、类型、状态筛选")
    @GetMapping("/list")
    public Result<Page<Activity>> getActivityList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "9") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String activityType,
            @RequestParam(required = false) Integer status
    ) {
        return Result.success(activityService.getActivityList(pageNum, pageSize, keyword, activityType, status));
    }

    /**
     * 获取活动详情（含报名人数）
     */
    @Operation(summary = "获取活动详情", description = "根据活动ID获取活动详细信息，包含报名人数")
    @GetMapping("/{id}")
    public Result<Activity> getActivityById(@PathVariable Long id) {
        return Result.success(activityService.getActivityDetail(id));
    }

    /**
     * 获取我的活动列表
     */
    @Operation(summary = "获取我的活动列表", description = "查询当前志愿者报名的活动列表")
    @GetMapping("/my")
    public Result<Page<Map<String, Object>>> getMyActivities(
            @RequestParam Long volunteerId,
            @RequestParam(required = false) Integer auditStatus,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        return Result.success(activityService.getMyActivities(volunteerId, auditStatus, pageNum, pageSize));
    }

    /**
     * 获取组织者的活动列表（组织者端）
     */
    @Operation(summary = "获取组织者的活动列表", description = "组织者查询自己创建的活动列表")
    @GetMapping("/organizer/{organizerId}")
    public Result<Page<Activity>> getOrganizerActivities(
            @PathVariable Long organizerId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        return Result.success(activityService.getOrganizerActivities(organizerId, keyword, status, pageNum, pageSize));
    }

    /**
     * 创建活动
     */
    @Operation(summary = "创建活动", description = "组织者创建新的志愿活动")
    @PostMapping("/create")
    public Result<String> createActivity(@RequestBody Activity activity) {
        return Result.success(activityService.createActivity(activity));
    }

    /**
     * 更新活动
     */
    @Operation(summary = "更新活动", description = "修改活动信息")
    @PutMapping("/update")
    public Result<String> updateActivity(@RequestBody Activity activity) {
        return Result.success(activityService.updateActivity(activity));
    }

    /**
     * 删除活动
     */
    @Operation(summary = "删除活动", description = "删除指定活动")
    @DeleteMapping("/{id}")
    public Result<String> deleteActivity(@PathVariable Long id) {
        return Result.success(activityService.deleteActivity(id));
    }

    /**
     * 发布活动
     */
    @Operation(summary = "发布活动", description = "将活动状态改为已发布，对志愿者可见")
    @PutMapping("/publish/{id}")
    public Result<String> publishActivity(@PathVariable Long id) {
        return Result.success(activityService.publishActivity(id));
    }

    /**
     * 取消活动
     */
    @Operation(summary = "取消活动", description = "取消已发布的活动")
    @PutMapping("/cancel/{id}")
    public Result<String> cancelActivity(@PathVariable Long id) {
        return Result.success(activityService.cancelActivity(id));
    }
}
