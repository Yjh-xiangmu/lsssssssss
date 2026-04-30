package com.volunteer.volunteersystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.volunteer.volunteersystem.Entity.User;
import com.volunteer.volunteersystem.mapper.ActivityMapper;
import com.volunteer.volunteersystem.mapper.ServiceRecordMapper;
import com.volunteer.volunteersystem.mapper.UserMapper;
import com.volunteer.volunteersystem.service.AdminService;
import com.volunteer.volunteersystem.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AdminServiceImpl implements AdminService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ActivityMapper activityMapper;

    @Autowired
    private ServiceRecordMapper serviceRecordMapper;

    // BCrypt 密码加密器
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Autowired
    private NotificationService notificationService;

    @Override
    public Map<String, Object> getGlobalStats() {
        Map<String, Object> map = new HashMap<>();
        Long userCount = userMapper.selectCount(new LambdaQueryWrapper<User>().ne(User::getUserType, 3));
        Long activityCount = activityMapper.selectCount(null);
        Long recordCount = serviceRecordMapper.selectCount(null);
        map.put("userCount", userCount);
        map.put("activityCount", activityCount);
        map.put("totalRecords", recordCount);
        return map;
    }

    @Override
    public Page<User> getUserList(Integer pageNum, Integer pageSize, String keyword, Integer type) {
        Page<User> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();

        if (type != null) {
            wrapper.eq(User::getUserType, type);
        } else {
            wrapper.ne(User::getUserType, 3);
        }

        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w.like(User::getUsername, keyword)
                    .or().like(User::getRealName, keyword)
                    .or().like(User::getPhone, keyword));
        }

        wrapper.orderByDesc(User::getCreateTime);
        return userMapper.selectPage(page, wrapper);
    }

    @Override
    public String updateUserStatus(Long id, Integer status) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setStatus(status);
        userMapper.updateById(user);
        return status == 1 ? "用户已解封" : "用户已封禁";
    }

    @Override
    public String addUser(User user) {
        if (user.getUsername() == null || user.getPassword() == null) {
            throw new RuntimeException("用户名和密码不能为空");
        }

        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getUsername, user.getUsername()));
        if (count > 0) {
            throw new RuntimeException("用户名已存在");
        }

        if (user.getStatus() == null) user.setStatus(1);
        if (user.getUserType() == null) user.setUserType(1);

        // 使用 BCrypt 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        int result = userMapper.insert(user);
        return result > 0 ? "添加成功" : "添加失败";
    }

    @Override
    public String updateUser(User user) {
        if (user.getId() == null) {
            throw new RuntimeException("用户ID不能为空");
        }

        // 如果密码为空，保留原密码；如果非空，加密新密码
        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            User oldUser = userMapper.selectById(user.getId());
            if (oldUser != null) {
                user.setPassword(oldUser.getPassword());
            }
        } else {
            // 使用 BCrypt 加密新密码
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }

        int result = userMapper.updateById(user);
        return result > 0 ? "修改成功" : "修改失败";
    }

    @Override
    public String deleteUser(Long id) {
        int result = userMapper.deleteById(id);
        return result > 0 ? "删除成功" : "删除失败";
    }

    @Override
    public String auditUser(Long id, Integer status) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setStatus(status);
        userMapper.updateById(user);

        // 通知组织者审核结果
        String resultText = status == 1 ? "已通过" : "被拒绝";
        notificationService.sendNotification(
                id,
                "注册审核结果",
                "您的组织者注册申请" + resultText,
                "ORGANIZER_PENDING",
                id
        );

        return "审核操作成功";
    }
}
