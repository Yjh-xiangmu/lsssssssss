package com.volunteer.volunteersystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.volunteer.volunteersystem.Entity.ActivityType;
import com.volunteer.volunteersystem.mapper.ActivityTypeMapper;
import com.volunteer.volunteersystem.service.ActivityTypeService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ActivityTypeServiceImpl extends ServiceImpl<ActivityTypeMapper, ActivityType> implements ActivityTypeService {

    @Override
    public List<ActivityType> getActiveTypeList() {
        LambdaQueryWrapper<ActivityType> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivityType::getStatus, 1)
                .orderByAsc(ActivityType::getSort);
        return list(wrapper);
    }

    @Override
    public String addType(ActivityType type) {
        if (type.getTypeName() == null || type.getTypeName().trim().isEmpty()) {
            throw new RuntimeException("类型名称不能为空");
        }
        if (type.getSort() == null) type.setSort(0);
        if (type.getStatus() == null) type.setStatus(1);

        boolean success = save(type);
        return success ? "添加成功" : "添加失败";
    }

    @Override
    public String updateType(ActivityType type) {
        if (type.getId() == null) {
            throw new RuntimeException("ID不能为空");
        }
        boolean success = updateById(type);
        return success ? "修改成功" : "修改失败";
    }

    @Override
    public String deleteType(Integer id) {
        boolean success = removeById(id);
        return success ? "删除成功" : "删除失败";
    }
}
