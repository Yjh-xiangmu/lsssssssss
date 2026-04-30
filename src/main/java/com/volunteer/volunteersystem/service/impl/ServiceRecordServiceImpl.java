package com.volunteer.volunteersystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.volunteer.volunteersystem.Entity.Activity;
import com.volunteer.volunteersystem.Entity.ServiceRecord;
import com.volunteer.volunteersystem.Entity.User;
import com.volunteer.volunteersystem.mapper.ActivityMapper;
import com.volunteer.volunteersystem.mapper.ServiceRecordMapper;
import com.volunteer.volunteersystem.mapper.UserMapper;
import com.volunteer.volunteersystem.service.ServiceRecordService;
import com.volunteer.volunteersystem.service.BadgeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ServiceRecordServiceImpl extends ServiceImpl<ServiceRecordMapper, ServiceRecord> implements ServiceRecordService {

    @Autowired
    private ServiceRecordMapper serviceRecordMapper;

    @Autowired
    private ActivityMapper activityMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private BadgeService badgeService;

    @Override
    public Map<String, Object> getVolunteerStats(Long volunteerId) {
        User user = userMapper.selectById(volunteerId);
        Map<String, Object> map = new HashMap<>();
        map.put("totalHours", (user != null && user.getTotalHours() != null) ? user.getTotalHours() : 0);
        map.put("totalPoints", (user != null && user.getPoints() != null) ? user.getPoints() : 0);

        Long count = serviceRecordMapper.selectCount(new LambdaQueryWrapper<ServiceRecord>()
                .eq(ServiceRecord::getVolunteerId, volunteerId));
        map.put("serviceCount", count);
        return map;
    }

    @Override
    public Page<Map<String, Object>> getRecordList(Long volunteerId, Integer pageNum, Integer pageSize) {
        Page<ServiceRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ServiceRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ServiceRecord::getVolunteerId, volunteerId)
                .orderByDesc(ServiceRecord::getCreateTime);

        serviceRecordMapper.selectPage(page, wrapper);

        List<Map<String, Object>> resultList = new ArrayList<>();
        for (ServiceRecord record : page.getRecords()) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", record.getId());
            map.put("serviceDate", record.getServiceDate());
            map.put("serviceHours", record.getServiceHours());
            map.put("recordType", record.getRecordType());
            map.put("auditStatus", record.getAuditStatus());
            map.put("auditor", record.getAuditor());
            map.put("remark", record.getRemark());
            map.put("balanceSnapshot", record.getBalanceSnapshot());

            int pointsEarned = 0;
            if (record.getActivityId() != null) {
                Activity activity = activityMapper.selectById(record.getActivityId());
                if (activity != null) {
                    map.put("activityName", activity.getTitle());

                    if (record.getAuditStatus() == 1) {
                        BigDecimal estimated = activity.getEstimatedHours();
                        Integer maxPoints = activity.getRewardPoints();
                        BigDecimal actual = record.getServiceHours();

                        if (estimated != null && estimated.doubleValue() > 0 && maxPoints != null) {
                            if (actual.compareTo(estimated) >= 0) {
                                pointsEarned = maxPoints;
                            } else {
                                pointsEarned = (int) (actual.doubleValue() / estimated.doubleValue() * maxPoints);
                            }
                        }
                    }
                } else {
                    map.put("activityName", "活动已删除");
                }
            } else {
                map.put("activityName", "系统调整");
            }
            map.put("pointsEarned", pointsEarned);

            resultList.add(map);
        }

        Page<Map<String, Object>> resultMap = new Page<>(pageNum, pageSize);
        resultMap.setRecords(resultList);
        resultMap.setTotal(page.getTotal());
        resultMap.setPages(page.getPages());
        return resultMap;
    }

    @Override
    public boolean applyMakeup(Long volunteerId, Long activityId, String startTime, String endTime, String reason, String proofImages) {
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean auditServiceRecord(Long recordId, Integer status, String auditor) {
        ServiceRecord record = serviceRecordMapper.selectById(recordId);
        if (record == null || record.getAuditStatus() != 0) {
            return false;
        }

        record.setAuditStatus(status);
        record.setAuditor(auditor);

        if (status == 1) {
            Activity activity = activityMapper.selectById(record.getActivityId());
            User user = userMapper.selectById(record.getVolunteerId());

            if (activity != null && user != null) {
                int pointsToAdd = 0;
                BigDecimal estimatedHours = activity.getEstimatedHours();
                Integer maxPoints = activity.getRewardPoints();
                BigDecimal actualHours = record.getServiceHours();

                if (estimatedHours != null && estimatedHours.compareTo(BigDecimal.ZERO) > 0 && maxPoints != null) {
                    if (actualHours.compareTo(estimatedHours) >= 0) {
                        pointsToAdd = maxPoints;
                    } else {
                        double ratio = actualHours.doubleValue() / estimatedHours.doubleValue();
                        pointsToAdd = (int) (ratio * maxPoints);
                    }
                }

                Integer currentPoints = user.getPoints() == null ? 0 : user.getPoints();
                int newBalance = currentPoints + pointsToAdd;

                user.setPoints(newBalance);

                Integer currentTotalPoints = user.getTotalPoints() == null ? 0 : user.getTotalPoints();
                user.setTotalPoints(currentTotalPoints + pointsToAdd);

                BigDecimal currentTotalHours = user.getTotalHours() == null ? BigDecimal.ZERO : user.getTotalHours();
                user.setTotalHours(currentTotalHours.add(actualHours));

                userMapper.updateById(user);

                record.setBalanceSnapshot(newBalance);
            }
        }

        serviceRecordMapper.updateById(record);

        // 审核通过时检查勋章 + 更新成长等级
        if (status == 1) {
            badgeService.checkAndAwardBadges(record.getVolunteerId());
            badgeService.updateUserLevel(record.getVolunteerId());
        }

        return true;
    }

    @Override
    public List<Map<String, Object>> getPendingMakeupList(Long organizerId) {
        // 查该组织者的所有活动
        List<Activity> activities = activityMapper.selectList(new LambdaQueryWrapper<Activity>()
                .eq(Activity::getOrganizerId, organizerId));

        if (activities.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> activityIds = activities.stream().map(Activity::getId).collect(Collectors.toList());

        // 查这些活动的待审核补录
        List<ServiceRecord> records = serviceRecordMapper.selectList(new LambdaQueryWrapper<ServiceRecord>()
                .in(ServiceRecord::getActivityId, activityIds)
                .eq(ServiceRecord::getRecordType, 2)
                .eq(ServiceRecord::getAuditStatus, 0)
                .orderByDesc(ServiceRecord::getCreateTime));

        // 组装显示数据
        List<Map<String, Object>> result = new ArrayList<>();
        for (ServiceRecord r : records) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", r.getId());
            map.put("serviceHours", r.getServiceHours());
            map.put("reason", r.getRemark());
            map.put("createTime", r.getCreateTime());

            Activity act = activityMapper.selectById(r.getActivityId());
            map.put("activityName", act != null ? act.getTitle() : "未知活动");

            User user = userMapper.selectById(r.getVolunteerId());
            map.put("volunteerName", user != null ? user.getRealName() : "未知志愿者");
            map.put("volunteerAvatar", user != null ? user.getAvatar() : "");

            result.add(map);
        }
        return result;
    }
}
