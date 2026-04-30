package com.volunteer.volunteersystem.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.volunteer.volunteersystem.common.Result;
import com.volunteer.volunteersystem.Entity.ActivityType;
import com.volunteer.volunteersystem.service.ActivityTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "活动类型管理", description = "活动类型增删改查接口")
@RestController
@RequestMapping("/api/activity-type")
public class ActivityTypeController {

    @Autowired
    private ActivityTypeService activityTypeService;

    /**
     * 获取所有活动类型（包含禁用的，供管理员列表展示）
     */
    @Operation(summary = "获取所有活动类型", description = "获取所有活动类型，包含禁用的类型")
    @GetMapping("/all")
    public Result<List<ActivityType>> getAllList() {
        LambdaQueryWrapper<ActivityType> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(ActivityType::getSort);
        return Result.success(activityTypeService.list(wrapper));
    }

    /**
     * 获取启用的活动类型（供组织者下拉框使用）
     */
    @Operation(summary = "获取启用的活动类型", description = "获取所有启用的活动类型，供组织者创建活动时选择")
    @GetMapping("/list")
    public Result<List<ActivityType>> getList() {
        return Result.success(activityTypeService.getActiveTypeList());
    }

    /**
     * 新增类型
     */
    @Operation(summary = "新增活动类型", description = "管理员新增活动类型")
    @PostMapping("/add")
    public Result<String> addType(@RequestBody ActivityType type) {
        return Result.success(activityTypeService.addType(type));
    }

    /**
     * 修改类型
     */
    @Operation(summary = "修改活动类型", description = "修改活动类型信息")
    @PutMapping("/update")
    public Result<String> updateType(@RequestBody ActivityType type) {
        return Result.success(activityTypeService.updateType(type));
    }

    /**
     * 删除类型
     */
    @Operation(summary = "删除活动类型", description = "删除指定的活动类型")
    @DeleteMapping("/{id}")
    public Result<String> deleteType(@PathVariable Integer id) {
        return Result.success(activityTypeService.deleteType(id));
    }
}
