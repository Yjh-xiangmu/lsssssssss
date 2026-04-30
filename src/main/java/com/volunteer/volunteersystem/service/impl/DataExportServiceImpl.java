package com.volunteer.volunteersystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.volunteer.volunteersystem.Entity.*;
import com.volunteer.volunteersystem.mapper.*;
import com.volunteer.volunteersystem.service.DataExportService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class DataExportServiceImpl implements DataExportService {

    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ActivityMapper activityMapper;

    @Autowired
    private EnrollmentMapper enrollmentMapper;

    @Autowired
    private ExchangeRecordMapper exchangeRecordMapper;

    @Override
    public byte[] exportVolunteers() {
        List<User> users = userMapper.selectList(
                new LambdaQueryWrapper<User>().eq(User::getUserType, 1).orderByDesc(User::getId));

        String[] headers = {"ID", "用户名", "真实姓名", "手机号", "身份证号", "社区", "技能",
                "邮箱", "地址", "累计服务时长(h)", "累计积分", "当前积分", "成长等级", "状态", "注册时间"};

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("志愿者数据");
            createHeaderRow(sheet, headers);

            String[] typeNames = {"青铜", "白银", "黄金", "铂金", "钻石"};
            int row = 1;
            for (User u : users) {
                Row r = sheet.createRow(row++);
                int c = 0;
                r.createCell(c++).setCellValue(u.getId());
                r.createCell(c++).setCellValue(n(u.getUsername()));
                r.createCell(c++).setCellValue(n(u.getRealName()));
                r.createCell(c++).setCellValue(n(u.getPhone()));
                r.createCell(c++).setCellValue(n(u.getIdCard()));
                r.createCell(c++).setCellValue(n(u.getCommunity()));
                r.createCell(c++).setCellValue(n(u.getSkills()));
                r.createCell(c++).setCellValue(n(u.getEmail()));
                r.createCell(c++).setCellValue(n(u.getAddress()));
                r.createCell(c++).setCellValue(u.getTotalHours() != null ? u.getTotalHours().doubleValue() : 0);
                r.createCell(c++).setCellValue(u.getTotalPoints() != null ? u.getTotalPoints() : 0);
                r.createCell(c++).setCellValue(u.getPoints() != null ? u.getPoints() : 0);
                r.createCell(c++).setCellValue(u.getStarLevel() != null && u.getStarLevel() >= 1 && u.getStarLevel() <= 5
                        ? typeNames[u.getStarLevel() - 1] : "青铜");
                r.createCell(c++).setCellValue(u.getStatus() != null && u.getStatus() == 1 ? "正常" : "禁用");
                r.createCell(c).setCellValue(u.getCreateTime() != null ? u.getCreateTime().format(DTF) : "");
            }
            autoSizeColumns(sheet, headers.length);
            return toBytes(wb);
        } catch (IOException e) {
            throw new RuntimeException("导出志愿者数据失败", e);
        }
    }

    @Override
    public byte[] exportActivities() {
        List<Activity> activities = activityMapper.selectList(
                new LambdaQueryWrapper<Activity>().orderByDesc(Activity::getId));

        String[] headers = {"ID", "活动标题", "活动类型", "区域", "招募人数", "已报名人数",
                "预计时长(h)", "奖励积分", "报名开始时间", "报名截止时间", "活动开始时间", "活动结束时间",
                "需要审核", "组织者ID", "状态", "创建时间"};

        String[] statusNames = {"草稿", "招募中", "进行中", "已结束", "已取消"};

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("活动数据");
            createHeaderRow(sheet, headers);

            int row = 1;
            for (Activity a : activities) {
                Row r = sheet.createRow(row++);
                int c = 0;
                r.createCell(c++).setCellValue(a.getId());
                r.createCell(c++).setCellValue(n(a.getTitle()));
                r.createCell(c++).setCellValue(n(a.getActivityType()));
                r.createCell(c++).setCellValue(n(a.getArea()));
                r.createCell(c++).setCellValue(a.getRecruitCount() != null ? a.getRecruitCount() : 0);
                r.createCell(c++).setCellValue(a.getEnrolledCount() != null ? a.getEnrolledCount() : 0);
                r.createCell(c++).setCellValue(a.getEstimatedHours() != null ? a.getEstimatedHours().doubleValue() : 0);
                r.createCell(c++).setCellValue(a.getRewardPoints() != null ? a.getRewardPoints() : 0);
                r.createCell(c++).setCellValue(a.getSignupStartTime() != null ? a.getSignupStartTime().format(DTF) : "");
                r.createCell(c++).setCellValue(a.getSignupEndTime() != null ? a.getSignupEndTime().format(DTF) : "");
                r.createCell(c++).setCellValue(a.getActivityStartTime() != null ? a.getActivityStartTime().format(DTF) : "");
                r.createCell(c++).setCellValue(a.getActivityEndTime() != null ? a.getActivityEndTime().format(DTF) : "");
                r.createCell(c++).setCellValue(a.getNeedAudit() != null && a.getNeedAudit() == 1 ? "是" : "否");
                r.createCell(c++).setCellValue(a.getOrganizerId() != null ? a.getOrganizerId() : 0);
                r.createCell(c++).setCellValue(a.getStatus() != null && a.getStatus() >= 0 && a.getStatus() <= 4
                        ? statusNames[a.getStatus()] : "未知");
                r.createCell(c).setCellValue(a.getCreateTime() != null ? a.getCreateTime().format(DTF) : "");
            }
            autoSizeColumns(sheet, headers.length);
            return toBytes(wb);
        } catch (IOException e) {
            throw new RuntimeException("导出活动数据失败", e);
        }
    }

    @Override
    public byte[] exportServiceRecords() {
        List<Enrollment> enrollments = enrollmentMapper.selectList(
                new LambdaQueryWrapper<Enrollment>().orderByDesc(Enrollment::getId));

        String[] headers = {"ID", "活动ID", "志愿者ID", "审核状态", "审核备注",
                "签到时间", "签退时间", "实际时长(h)", "奖励发放状态", "创建时间"};

        String[] auditNames = {"待审核", "通过", "拒绝"};

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("服务记录");
            createHeaderRow(sheet, headers);

            int row = 1;
            for (Enrollment e : enrollments) {
                Row r = sheet.createRow(row++);
                int c = 0;
                r.createCell(c++).setCellValue(e.getId());
                r.createCell(c++).setCellValue(e.getActivityId());
                r.createCell(c++).setCellValue(e.getVolunteerId());
                r.createCell(c++).setCellValue(e.getAuditStatus() != null && e.getAuditStatus() >= 0 && e.getAuditStatus() <= 2
                        ? auditNames[e.getAuditStatus()] : "未知");
                r.createCell(c++).setCellValue(n(e.getAuditRemark()));
                r.createCell(c++).setCellValue(e.getSignInTime() != null ? e.getSignInTime().format(DTF) : "");
                r.createCell(c++).setCellValue(e.getSignOutTime() != null ? e.getSignOutTime().format(DTF) : "");
                r.createCell(c++).setCellValue(e.getActualHours() != null ? e.getActualHours().doubleValue() : 0);
                r.createCell(c++).setCellValue(e.getRewardStatus() != null && e.getRewardStatus() == 1 ? "已发放" : "未发放");
                r.createCell(c).setCellValue(e.getCreateTime() != null ? e.getCreateTime().format(DTF) : "");
            }
            autoSizeColumns(sheet, headers.length);
            return toBytes(wb);
        } catch (IOException e) {
            throw new RuntimeException("导出服务记录失败", e);
        }
    }

    @Override
    public byte[] exportExchangeRecords() {
        List<ExchangeRecord> records = exchangeRecordMapper.selectList(
                new LambdaQueryWrapper<ExchangeRecord>().orderByDesc(ExchangeRecord::getId));

        String[] headers = {"ID", "订单号", "志愿者ID", "商品ID", "商品名称", "数量",
                "消耗积分", "发货状态", "收件人", "手机号", "收货地址", "兑换时间"};

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("兑换记录");
            createHeaderRow(sheet, headers);

            int row = 1;
            for (ExchangeRecord er : records) {
                Row r = sheet.createRow(row++);
                int c = 0;
                r.createCell(c++).setCellValue(er.getId());
                r.createCell(c++).setCellValue(n(er.getOrderNo()));
                r.createCell(c++).setCellValue(er.getVolunteerId());
                r.createCell(c++).setCellValue(er.getProductId());
                r.createCell(c++).setCellValue(n(er.getProductName()));
                r.createCell(c++).setCellValue(er.getQuantity() != null ? er.getQuantity() : 0);
                r.createCell(c++).setCellValue(er.getTotalPoints() != null ? er.getTotalPoints() : 0);
                r.createCell(c++).setCellValue(er.getReceiveStatus() != null && er.getReceiveStatus() == 1 ? "已发货" : "待发货");
                r.createCell(c++).setCellValue(n(er.getReceiverName()));
                r.createCell(c++).setCellValue(n(er.getReceiverPhone()));
                r.createCell(c++).setCellValue(n(er.getReceiverAddress()));
                r.createCell(c).setCellValue(er.getCreateTime() != null ? er.getCreateTime().format(DTF) : "");
            }
            autoSizeColumns(sheet, headers.length);
            return toBytes(wb);
        } catch (IOException e) {
            throw new RuntimeException("导出兑换记录失败", e);
        }
    }

    private void createHeaderRow(Sheet sheet, String[] headers) {
        Row headerRow = sheet.createRow(0);
        CellStyle style = sheet.getWorkbook().createCellStyle();
        Font font = sheet.getWorkbook().createFont();
        font.setBold(true);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.PALE_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(style);
        }
    }

    private void autoSizeColumns(Sheet sheet, int count) {
        for (int i = 0; i < count; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    private byte[] toBytes(XSSFWorkbook wb) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        wb.write(baos);
        return baos.toByteArray();
    }

    private String n(String s) {
        return s != null ? s : "";
    }
}
