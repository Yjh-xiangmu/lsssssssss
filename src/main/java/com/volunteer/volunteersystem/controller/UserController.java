package com.volunteer.volunteersystem.controller;

import com.volunteer.volunteersystem.common.Result;
import com.volunteer.volunteersystem.Entity.User;
import com.volunteer.volunteersystem.domain.dto.ChangePasswordRequest;
import com.volunteer.volunteersystem.domain.dto.EmailLoginRequest;
import com.volunteer.volunteersystem.domain.dto.ForgotPasswordRequest;
import com.volunteer.volunteersystem.domain.dto.LoginRequest;
import com.volunteer.volunteersystem.domain.dto.RegisterRequest;
import com.volunteer.volunteersystem.domain.dto.UpdateUserRequest;
import com.volunteer.volunteersystem.domain.vo.LoginRequestVO;
import com.volunteer.volunteersystem.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "用户管理", description = "用户登录、注册、信息修改等接口")
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 用户登录
     */
    @Operation(summary = "用户登录", description = "用户通过用户名和密码登录系统")
    @PostMapping("/login")
    public Result<LoginRequestVO> login(@Valid @RequestBody LoginRequest requestParam) {
        return Result.success(userService.login(requestParam));
    }

    @Operation(summary = "邮箱登录", description = "用户通过邮箱和验证码登录系统")
    @PostMapping("/login-email")
    public Result<LoginRequestVO> loginByEmail(@Valid @RequestBody EmailLoginRequest request) {
        return Result.success(userService.loginByEmail(request));
    }

    @Operation(summary = "忘记密码", description = "通过邮箱验证码重置密码")
    @PostMapping("/forgot-password")
    public Result<String> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return Result.success(userService.resetPassword(request));
    }

    /**
     * 用户注册
     */
    @Operation(summary = "用户注册", description = "新用户注册账号，可同时上传头像")
    @PostMapping("/register")
    public Result<String> register(
            @Valid @RequestPart RegisterRequest request,
            @RequestPart(value = "avatar", required = false) MultipartFile avatar) {
        return Result.success(userService.register(request, avatar));
    }

    /**
     * 获取用户信息
     */
    @Operation(summary = "获取用户信息", description = "根据用户ID查询用户详细信息")
    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        return Result.success(user);
    }

    /**
     * 更新用户信息
     */
    @Operation(summary = "更新用户信息", description = "修改用户个人信息")
    @PutMapping("/update")
    public Result<String> updateUserInfo(@RequestBody UpdateUserRequest request) {
        boolean success = userService.updateUserInfo(
                request.getUserId(),
                request.getRealName(),
                request.getPhone(),
                request.getEmail(),
                request.getAddress(),
                request.getSkills()
        );
        return success ? Result.success("更新成功") : Result.error("更新失败");
    }

    /**
     * 修改密码
     */
    @Operation(summary = "修改密码", description = "用户修改登录密码")
    @PostMapping("/change-password")
    public Result<String> changePassword(@RequestBody ChangePasswordRequest request) {
        boolean success = userService.changePassword(
                request.getUserId(),
                request.getOldPassword(),
                request.getNewPassword()
        );
        return success ? Result.success("密码修改成功") : Result.error("密码修改失败");
    }

    /**
     * 上传用户头像
     */
    @Operation(summary = "上传用户头像", description = "用户上传或更新个人头像")
    @PostMapping("/avatar")
    public Result<String> uploadAvatar(
            @RequestParam Long userId,
            @RequestParam MultipartFile file) {
        return Result.success(userService.uploadAvatar(userId, file));
    }

    @Operation(summary = "用户登出", description = "退出登录，清除服务端令牌")
    @PostMapping("/logout")
    public Result<String> logout(jakarta.servlet.http.HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        if (userId != null) {
            userService.logout(userId);
        }
        return Result.success("已退出登录");
    }
}
