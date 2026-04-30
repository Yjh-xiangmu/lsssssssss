package com.volunteer.volunteersystem.controller;

import com.volunteer.volunteersystem.common.Result;
import com.volunteer.volunteersystem.service.AiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "AI 智能助手", description = "智能对话、年度报告生成等接口")
@RestController
@RequestMapping("/api/ai")
public class AiController {

    @Autowired
    private AiService aiService;

    /**
     * 智能对话接口
     */
    @Operation(summary = "智能对话", description = "AI智能助手对话接口")
    @PostMapping("/chat")
    public Result<String> chat(@RequestBody Map<String, Object> params) {
        String message = (String) params.get("message");
        Long volunteerId = params.get("volunteerId") != null ? Long.valueOf(params.get("volunteerId").toString()) : null;

        if (message == null || message.trim().isEmpty()) {
            return Result.error("请输入内容");
        }

        return Result.success(aiService.chat(message, volunteerId));
    }

    /**
     * 生成年度报告
     */
    @Operation(summary = "生成年度报告", description = "AI生成志愿者年度服务报告")
    @PostMapping("/report")
    public Result<String> generateReport(@RequestBody Map<String, Object> params) {
        Long volunteerId = Long.valueOf(params.get("volunteerId").toString());
        return Result.success(aiService.generateReport(volunteerId));
    }
}
