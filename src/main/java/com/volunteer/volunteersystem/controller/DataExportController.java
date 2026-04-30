package com.volunteer.volunteersystem.controller;

import com.volunteer.volunteersystem.service.DataExportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Tag(name = "数据导出", description = "管理员数据导出与报表接口")
@RestController
@RequestMapping("/api/admin/export")
public class DataExportController {

    @Autowired
    private DataExportService dataExportService;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Operation(summary = "导出志愿者数据", description = "导出所有志愿者的基本信息为Excel文件")
    @GetMapping("/volunteers")
    public ResponseEntity<byte[]> exportVolunteers() {
        byte[] data = dataExportService.exportVolunteers();
        String fileName = "志愿者数据_" + LocalDate.now().format(FMT) + ".xlsx";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .body(data);
    }

    @Operation(summary = "导出活动数据", description = "导出所有活动信息为Excel文件")
    @GetMapping("/activities")
    public ResponseEntity<byte[]> exportActivities() {
        byte[] data = dataExportService.exportActivities();
        String fileName = "活动数据_" + LocalDate.now().format(FMT) + ".xlsx";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .body(data);
    }

    @Operation(summary = "导出服务记录", description = "导出所有报名签到记录为Excel文件")
    @GetMapping("/service-records")
    public ResponseEntity<byte[]> exportServiceRecords() {
        byte[] data = dataExportService.exportServiceRecords();
        String fileName = "服务记录_" + LocalDate.now().format(FMT) + ".xlsx";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .body(data);
    }

    @Operation(summary = "导出兑换记录", description = "导出所有积分兑换记录为Excel文件")
    @GetMapping("/exchange-records")
    public ResponseEntity<byte[]> exportExchangeRecords() {
        byte[] data = dataExportService.exportExchangeRecords();
        String fileName = "兑换记录_" + LocalDate.now().format(FMT) + ".xlsx";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .body(data);
    }
}
