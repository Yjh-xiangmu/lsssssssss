package com.volunteer.volunteersystem.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.volunteer.volunteersystem.common.Result;
import com.volunteer.volunteersystem.domain.dto.AuditServiceRecordRequest;
import com.volunteer.volunteersystem.domain.dto.MakeupRequest;
import com.volunteer.volunteersystem.service.ServiceRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "服务记录", description = "志愿者服务记录、补录申请与审核等接口")
@RestController
@RequestMapping("/api/service-record")
public class ServiceRecordController {

    @Autowired
    private ServiceRecordService serviceRecordService;

    /**
     * 志愿者统计数据
     */
    @Operation(summary = "获取志愿者统计数据", description = "获取志愿者的服务统计数据")
    @GetMapping("/stats/{volunteerId}")
    public Result<Map<String, Object>> getVolunteerStats(@PathVariable Long volunteerId) {
        return Result.success(serviceRecordService.getVolunteerStats(volunteerId));
    }

    /**
     * 服务记录列表
     */
    @Operation(summary = "查询服务记录列表", description = "分页查询志愿者的服务记录")
    @GetMapping("/list")
    public Result<Page<Map<String, Object>>> getRecordList(
            @RequestParam Long volunteerId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(serviceRecordService.getRecordList(volunteerId, pageNum, pageSize));
    }

    /**
     * 申请补录
     */
    @Operation(summary = "申请补录服务记录", description = "志愿者申请补录服务时长")
    @PostMapping("/makeup")
    public Result<String> applyMakeup(@RequestBody MakeupRequest request) {
        boolean success = serviceRecordService.applyMakeup(
                request.getVolunteerId(), request.getActivityId(),
                request.getStartTime(), request.getEndTime(),
                request.getReason(), request.getProofImages());
        return success ? Result.success("申请已提交，请等待审核") : Result.error("申请失败");
    }

    /**
     * 获取待审核补录列表
     */
    @Operation(summary = "获取待审核补录列表", description = "组织者获取待审核的补录申请列表")
    @GetMapping("/organizer/pending/{organizerId}")
    public Result<List<Map<String, Object>>> getPendingMakeupList(@PathVariable Long organizerId) {
        return Result.success(serviceRecordService.getPendingMakeupList(organizerId));
    }

    /**
     * 审核服务记录
     */
    @Operation(summary = "审核服务记录", description = "组织者审核志愿者的补录申请")
    @PutMapping("/audit")
    public Result<String> auditMakeup(@RequestBody AuditServiceRecordRequest req) {
        boolean success = serviceRecordService.auditServiceRecord(req.getId(), req.getStatus(), "组织者");
        return success ? Result.success(req.getStatus() == 1 ? "审核通过" : "已驳回") : Result.error("操作失败");
    }
}
