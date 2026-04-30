package com.volunteer.volunteersystem.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.volunteer.volunteersystem.Entity.User;

import java.util.Map;

public interface AdminService {

    /**
     * 首页数据统计
     */
    Map<String, Object> getGlobalStats();

    /**
     * 用户管理列表（支持按类型筛选）
     */
    Page<User> getUserList(Integer pageNum, Integer pageSize, String keyword, Integer type);

    /**
     * 封禁/解封用户
     */
    String updateUserStatus(Long id, Integer status);

    /**
     * 管理员新增用户
     */
    String addUser(User user);

    /**
     * 管理员修改用户
     */
    String updateUser(User user);

    /**
     * 管理员删除用户
     */
    String deleteUser(Long id);

    /**
     * 组织者注册审核
     */
    String auditUser(Long id, Integer status);
}
