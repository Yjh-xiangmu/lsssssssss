package com.volunteer.volunteersystem.controller;

import com.volunteer.volunteersystem.common.Result;
import com.volunteer.volunteersystem.service.OrganizerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "组织者", description = "组织者工作台等接口")
@RestController
@RequestMapping("/api/organizer")
public class OrganizerController {

    @Autowired
    private OrganizerService organizerService;

    /**
     * 获取组织者工作台数据
     */
    @Operation(summary = "获取组织者工作台数据", description = "获取组织者的统计数据和工作台信息")
    @GetMapping("/dashboard/{organizerId}")
    public Result<Map<String, Object>> getDashboard(@PathVariable Long organizerId) {
        try {
            Map<String, Object> dashboard = organizerService.getOrganizerDashboard(organizerId);
            return Result.success(dashboard);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("加载失败：" + e.getMessage());
        }
    }
}