package com.volunteer.volunteersystem.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.volunteer.volunteersystem.Entity.User;
import com.volunteer.volunteersystem.common.Result;
import com.volunteer.volunteersystem.domain.dto.StatusRequest;
import com.volunteer.volunteersystem.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "管理员", description = "系统管理、用户管理、审核等接口")
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    /**
     * 首页数据统计
     */
    @Operation(summary = "首页数据统计", description = "获取系统全局统计数据")
    @GetMapping("/stats")
    public Result<Map<String, Object>> getGlobalStats() {
        return Result.success(adminService.getGlobalStats());
    }

    /**
     * 用户管理列表（支持按类型筛选）
     */
    @Operation(summary = "用户管理列表", description = "分页查询用户列表，支持按类型筛选")
    @GetMapping("/users")
    public Result<Page<User>> getUserList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer type
    ) {
        return Result.success(adminService.getUserList(pageNum, pageSize, keyword, type));
    }

    /**
     * 封禁/解封用户
     */
    @Operation(summary = "封禁/解封用户", description = "管理员封禁或解封用户账号")
    @PutMapping("/user/status")
    public Result<String> updateUserStatus(@RequestBody StatusRequest req) {
        return Result.success(adminService.updateUserStatus(req.getId(), req.getStatus()));
    }

    /**
     * 管理员新增用户
     */
    @Operation(summary = "新增用户", description = "管理员新增系统用户")
    @PostMapping("/user/add")
    public Result<String> addUser(@RequestBody User user) {
        return Result.success(adminService.addUser(user));
    }

    /**
     * 管理员修改用户
     */
    @Operation(summary = "修改用户", description = "管理员修改用户信息")
    @PutMapping("/user/update")
    public Result<String> updateUser(@RequestBody User user) {
        return Result.success(adminService.updateUser(user));
    }

    /**
     * 管理员删除用户
     */
    @Operation(summary = "删除用户", description = "管理员删除用户")
    @DeleteMapping("/user/{id}")
    public Result<String> deleteUser(@PathVariable Long id) {
        return Result.success(adminService.deleteUser(id));
    }

    /**
     * 组织者注册审核
     */
    @Operation(summary = "组织者注册审核", description = "管理员审核组织者注册申请")
    @PutMapping("/user/audit")
    public Result<String> auditUser(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        return Result.success(adminService.auditUser(id, status));
    }
}
