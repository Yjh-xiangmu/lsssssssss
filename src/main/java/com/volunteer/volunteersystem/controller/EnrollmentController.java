package com.volunteer.volunteersystem.controller;

import com.volunteer.volunteersystem.common.Result;
import com.volunteer.volunteersystem.domain.dto.AuditEnrollmentRequest;
import com.volunteer.volunteersystem.domain.dto.EnrollRequest;
import com.volunteer.volunteersystem.domain.dto.UpdateHoursRequest;
import com.volunteer.volunteersystem.service.EnrollmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 报名与结算管理控制器
 */
@Tag(name = "报名与签到", description = "活动报名、取消、审核、签到签退、时长确认等接口")
@RestController
@RequestMapping("/api/enrollment")
public class EnrollmentController {

    @Autowired
    private EnrollmentService enrollmentService;

    /**
     * 志愿者报名活动
     */
    @Operation(summary = "志愿者报名活动", description = "志愿者报名参与指定活动")
    @PostMapping("/enroll")
    public Result<String> enrollActivity(@RequestBody EnrollRequest request) {
        return Result.success(enrollmentService.enrollActivityWithAutoAudit(request.getActivityId(), request.getVolunteerId()));
    }

    /**
     * 志愿者取消报名
     */
    @Operation(summary = "志愿者取消报名", description = "志愿者取消已报名的活动")
    @PostMapping("/cancel")
    public Result<String> cancelEnrollment(@RequestBody EnrollRequest request) {
        return Result.success(enrollmentService.cancelEnrollmentWithCheck(request.getActivityId(), request.getVolunteerId()));
    }

    /**
     * 检查是否已报名
     */
    @Operation(summary = "检查是否已报名", description = "检查志愿者是否已报名指定活动")
    @GetMapping("/check")
    public Result<Boolean> checkEnrolled(@RequestParam Long activityId, @RequestParam Long volunteerId) {
        return Result.success(enrollmentService.checkEnrolled(activityId, volunteerId));
    }

    /**
     * 获取某活动的详细报名名单
     */
    @Operation(summary = "获取活动报名名单", description = "获取指定活动的所有报名记录")
    @GetMapping("/activity/{activityId}")
    public Result<List<Map<String, Object>>> getActivityEnrollments(@PathVariable Long activityId) {
        return Result.success(enrollmentService.getActivityEnrollments(activityId));
    }

    /**
     * 报名审核
     */
    @Operation(summary = "报名审核", description = "组织者审核志愿者的报名申请")
    @PutMapping("/audit")
    public Result<String> auditEnrollment(@RequestBody AuditEnrollmentRequest request) {
        return Result.success(enrollmentService.auditEnrollment(request.getId(), request.getStatus(), request.getRemark()));
    }

    /**
     * 志愿者签到
     */
    @Operation(summary = "志愿者签到", description = "志愿者活动签到")
    @PutMapping("/checkIn/{id}")
    public Result<String> checkIn(@PathVariable Long id) {
        return Result.success(enrollmentService.checkIn(id));
    }

    /**
     * 志愿者签退
     */
    @Operation(summary = "志愿者签退", description = "志愿者活动签退")
    @PutMapping("/checkOut/{id}")
    public Result<String> checkOut(@PathVariable Long id) {
        return Result.success(enrollmentService.checkOut(id));
    }

    /**
     * 修改时长
     */
    @Operation(summary = "修改服务时长", description = "组织者修改志愿者的服务时长")
    @PutMapping("/updateHours")
    public Result<String> updateHours(@RequestBody UpdateHoursRequest req) {
        return Result.success(enrollmentService.updateHours(req.getId(), req.getHours()));
    }

    /**
     * 确认发放时长和积分（核心结算接口）
     */
    @Operation(summary = "确认发放时长和积分", description = "确认并发放志愿者的服务时长和积分")
    @PutMapping("/confirmHours/{id}")
    public Result<String> confirmHours(@PathVariable Long id) {
        return Result.success(enrollmentService.confirmHours(id));
    }
}
