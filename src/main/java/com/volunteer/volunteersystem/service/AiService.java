package com.volunteer.volunteersystem.service;

public interface AiService {

    /**
     * 智能对话
     */
    String chat(String message, Long volunteerId);

    /**
     * 生成年度报告
     */
    String generateReport(Long volunteerId);
}
