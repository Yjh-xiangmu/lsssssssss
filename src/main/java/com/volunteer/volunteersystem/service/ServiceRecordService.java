package com.volunteer.volunteersystem.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.volunteer.volunteersystem.Entity.ServiceRecord;

import java.util.List;
import java.util.Map;

public interface ServiceRecordService extends IService<ServiceRecord> {

    /**
     * 统计志愿者数据
     */
    Map<String, Object> getVolunteerStats(Long volunteerId);

    /**
     * 获取记录列表
     */
    Page<Map<String, Object>> getRecordList(Long volunteerId, Integer pageNum, Integer pageSize);

    /**
     * 申请补录
     */
    boolean applyMakeup(Long volunteerId, Long activityId, String startTime, String endTime, String reason, String proofImages);

    /**
     * 审核服务记录
     */
    boolean auditServiceRecord(Long recordId, Integer status, String auditor);

    /**
     * 获取待审核补录列表
     */
    List<Map<String, Object>> getPendingMakeupList(Long organizerId);
}
