package com.volunteer.volunteersystem.controller;

import com.volunteer.volunteersystem.common.Result;
import com.volunteer.volunteersystem.service.BadgeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 勋章与成长体系控制器
 */
@Tag(name = "勋章与成长", description = "勋章展示、成长等级、成就进度等接口")
@RestController
@RequestMapping("/api/badge")
public class BadgeController {

    @Autowired
    private BadgeService badgeService;

    @Operation(summary = "获取所有勋章（含获得状态）", description = "获取所有勋章定义，标记当前用户是否已获得")
    @GetMapping("/all")
    public Result<List<Map<String, Object>>> getAllBadges(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        return Result.success(badgeService.getAllBadgesWithStatus(userId));
    }

    @Operation(summary = "获取我的勋章", description = "获取当前用户已获得的所有勋章")
    @GetMapping("/my")
    public Result<List<Map<String, Object>>> getMyBadges(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        return Result.success(badgeService.getUserBadges(userId));
    }

    @Operation(summary = "获取成长进度", description = "获取当前用户的成长等级、下一等级、进度百分比、勋章统计")
    @GetMapping("/my-progress")
    public Result<Map<String, Object>> getMyProgress(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        return Result.success(badgeService.getUserProgress(userId));
    }
}
