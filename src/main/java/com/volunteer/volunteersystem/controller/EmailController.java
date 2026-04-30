package com.volunteer.volunteersystem.controller;

import com.volunteer.volunteersystem.common.Result;
import com.volunteer.volunteersystem.service.EmailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "邮箱验证码", description = "邮箱验证码发送与校验接口")
@RestController
@RequestMapping("/api/email")
public class EmailController {

    @Autowired
    private EmailService emailService;

    @Operation(summary = "发送邮箱验证码", description = "向指定邮箱发送6位数字验证码，有效期3分钟")
    @PostMapping("/send-code")
    public Result<String> sendCode(@RequestBody Map<String, String> params) {
        String email = params.get("email");
        if (email == null || email.trim().isEmpty()) {
            return Result.error("邮箱不能为空");
        }
        try {
            emailService.sendEmailCode(email);
            return Result.success("验证码已发送");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
