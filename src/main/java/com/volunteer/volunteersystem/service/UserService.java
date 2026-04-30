package com.volunteer.volunteersystem.service;

import com.volunteer.volunteersystem.Entity.User;
import com.volunteer.volunteersystem.domain.dto.EmailLoginRequest;
import com.volunteer.volunteersystem.domain.dto.ForgotPasswordRequest;
import com.volunteer.volunteersystem.domain.dto.LoginRequest;
import com.volunteer.volunteersystem.domain.dto.RegisterRequest;
import com.volunteer.volunteersystem.domain.vo.LoginRequestVO;
import org.springframework.web.multipart.MultipartFile;

public interface UserService {
    LoginRequestVO login(LoginRequest requestParam);

    String register(RegisterRequest request, MultipartFile avatar);

    /**
     * 更新用户信息
     */
    boolean updateUserInfo(Long userId, String realName, String phone, String email, String address, String skills);

    /**
     * 修改密码
     */
    boolean changePassword(Long userId, String oldPassword, String newPassword);

    /**
     * 获取用户信息（脱敏）
     */
    User getUserById(Long userId);

    /**
     * 上传用户头像
     */
    String uploadAvatar(Long userId, MultipartFile file);

    LoginRequestVO loginByEmail(EmailLoginRequest request);
    String resetPassword(ForgotPasswordRequest request);
    void logout(Long userId);
}
