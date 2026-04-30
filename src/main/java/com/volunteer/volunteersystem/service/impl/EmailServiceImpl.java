package com.volunteer.volunteersystem.service.impl;

import com.volunteer.volunteersystem.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.concurrent.TimeUnit;

@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String EMAIL_CODE_PREFIX = "email:code:";
    private static final long CODE_EXPIRE_MINUTES = 3;

    @Override
    public void sendEmailCode(String email) {
        String code = generateCode();
        String redisKey = EMAIL_CODE_PREFIX + email;

        Long remaining = redisTemplate.getExpire(redisKey, TimeUnit.SECONDS);
        if (remaining != null && remaining > 120) {
            throw new RuntimeException("验证码发送频繁，请1分钟后再试");
        }

        redisTemplate.opsForValue().set(redisKey, code, CODE_EXPIRE_MINUTES, TimeUnit.MINUTES);

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("3600382089@qq.com");
            message.setTo(email);
            message.setSubject("爱心互助社区 — 邮箱验证码");
            message.setText("您的验证码为：" + code + "，有效期3分钟，请勿泄露给他人。");
            mailSender.send(message);
            log.info("验证码已发送至 {}", email);
        } catch (Exception e) {
            log.error("邮件发送失败: {}", e.getMessage());
            throw new RuntimeException("邮件发送失败，请检查邮箱地址或稍后重试");
        }
    }

    @Override
    public boolean verifyEmailCode(String email, String code) {
        String redisKey = EMAIL_CODE_PREFIX + email;
        Object stored = redisTemplate.opsForValue().get(redisKey);
        if (stored == null) {
            return false;
        }
        boolean match = stored.toString().equalsIgnoreCase(code);
        if (match) {
            redisTemplate.delete(redisKey);
        }
        return match;
    }

    private String generateCode() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
}
