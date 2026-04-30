package com.volunteer.volunteersystem.controller;

import cn.hutool.captcha.LineCaptcha;
import cn.hutool.captcha.CaptchaUtil;
import com.volunteer.volunteersystem.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Tag(name = "验证码", description = "图形验证码和邮箱验证码接口")
@RestController
@RequestMapping("/api/captcha")
public class CaptchaController {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Operation(summary = "获取图形验证码", description = "生成4位随机字母验证码图片，验证码存入Redis")
    @GetMapping(value = "/image", produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] getCaptchaImage(HttpServletResponse response) {
        LineCaptcha captcha = CaptchaUtil.createLineCaptcha(120, 40, 4, 6);
        String code = captcha.getCode();
        String captchaKey = UUID.randomUUID().toString().replace("-", "");

        redisTemplate.opsForValue().set("captcha:" + captchaKey, code.toLowerCase(), 5, TimeUnit.MINUTES);

        response.setHeader("Captcha-Key", captchaKey);
        response.setHeader("Access-Control-Expose-Headers", "Captcha-Key");

        try {
            return captcha.getImageBytes();
        } catch (Exception e) {
            throw new RuntimeException("验证码生成失败");
        }
    }
}
