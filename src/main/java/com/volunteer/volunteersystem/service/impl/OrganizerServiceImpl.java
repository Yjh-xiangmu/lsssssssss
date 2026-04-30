package com.volunteer.volunteersystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.volunteer.volunteersystem.Entity.Activity;
import com.volunteer.volunteersystem.Entity.Enrollment;
import com.volunteer.volunteersystem.Entity.MakeupRecord;
import com.volunteer.volunteersystem.mapper.ActivityMapper;
import com.volunteer.volunteersystem.mapper.EnrollmentMapper;
import com.volunteer.volunteersystem.mapper.MakeupRecordMapper;
import com.volunteer.volunteersystem.service.OrganizerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OrganizerServiceImpl implements OrganizerService {

    @Autowired
    private EnrollmentMapper enrollmentMapper;

    @Autowired
    private MakeupRecordMapper makeupRecordMapper;

    @Autowired
    private ActivityMapper activityMapper;

    @Override
    public Map<String, Object> getOrganizerDashboard(Long organizerId) {
        Map<String, Object> dashboard = new HashMap<>();

        // Get activity IDs belonging to this organizer
        LambdaQueryWrapper<Activity> orgActivityQuery = new LambdaQueryWrapper<>();
        orgActivityQuery.eq(Activity::getOrganizerId, organizerId)
                .select(Activity::getId);
        List<Long> orgActivityIds = activityMapper.selectList(orgActivityQuery)
                .stream().map(Activity::getId).collect(Collectors.toList());

        // Pending enrollments: only for this organizer's activities
        long pendingEnrollments = 0;
        if (!orgActivityIds.isEmpty()) {
            LambdaQueryWrapper<Enrollment> enrollmentQuery = new LambdaQueryWrapper<>();
            enrollmentQuery.in(Enrollment::getActivityId, orgActivityIds)
                    .eq(Enrollment::getAuditStatus, 0);
            pendingEnrollments = enrollmentMapper.selectCount(enrollmentQuery);
        }
        dashboard.put("pendingEnrollments", pendingEnrollments);

        // Pending makeup records: only for this organizer's activities
        long pendingMakeups = 0;
        if (!orgActivityIds.isEmpty()) {
            LambdaQueryWrapper<MakeupRecord> makeupQuery = new LambdaQueryWrapper<>();
            makeupQuery.in(MakeupRecord::getActivityId, orgActivityIds)
                    .eq(MakeupRecord::getAuditStatus, 0);
            pendingMakeups = makeupRecordMapper.selectCount(makeupQuery);
        }
        dashboard.put("pendingMakeups", pendingMakeups);

        // Today's activities for this organizer
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().plusDays(1).atStartOfDay();
        LambdaQueryWrapper<Activity> todayQuery = new LambdaQueryWrapper<>();
        todayQuery.eq(Activity::getOrganizerId, organizerId)
                .between(Activity::getActivityStartTime, startOfDay, endOfDay);
        dashboard.put("todayActivities", activityMapper.selectCount(todayQuery));

        // This month's activities for this organizer
        LocalDateTime startOfMonth = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LambdaQueryWrapper<Activity> monthQuery = new LambdaQueryWrapper<>();
        monthQuery.eq(Activity::getOrganizerId, organizerId)
                .ge(Activity::getActivityStartTime, startOfMonth);
        dashboard.put("monthActivities", activityMapper.selectCount(monthQuery));

        return dashboard;
    }
}
