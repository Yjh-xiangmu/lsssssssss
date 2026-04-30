package com.volunteer.volunteersystem.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.volunteer.volunteersystem.Entity.ActivityType;

import java.util.List;

public interface ActivityTypeService extends IService<ActivityType> {

    /**
     * 获取启用的活动类型列表
     */
    List<ActivityType> getActiveTypeList();

    /**
     * 新增活动类型
     */
    String addType(ActivityType type);

    /**
     * 修改活动类型
     */
    String updateType(ActivityType type);

    /**
     * 删除活动类型
     */
    String deleteType(Integer id);
}
