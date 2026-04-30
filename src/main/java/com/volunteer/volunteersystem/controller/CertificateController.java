package com.volunteer.volunteersystem.controller;

import com.volunteer.volunteersystem.Entity.Certificate;
import com.volunteer.volunteersystem.common.Result;
import com.volunteer.volunteersystem.service.CertificateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "服务证书", description = "志愿者服务证书生成、查看与下载等接口")
@RestController
@RequestMapping("/api/certificate")
public class CertificateController {

    @Autowired
    private CertificateService certificateService;

    @Operation(summary = "获取我的证书列表", description = "获取当前志愿者的所有服务证书")
    @GetMapping("/my")
    public Result<List<Map<String, Object>>> getMyCertificates(@RequestParam Long volunteerId) {
        return Result.success(certificateService.getVolunteerCertificates(volunteerId));
    }

    @Operation(summary = "生成服务证书", description = "为指定报名记录生成服务证书")
    @PostMapping("/generate/{enrollmentId}")
    public Result<Map<String, Object>> generateCertificate(@PathVariable Long enrollmentId) {
        Certificate cert = certificateService.generateCertificate(enrollmentId);
        return Result.success(certificateService.getCertificateDetail(cert.getId()));
    }

    @Operation(summary = "下载证书PDF", description = "下载指定证书的PDF文件")
    @GetMapping("/download/{certId}")
    public ResponseEntity<Resource> downloadCertificate(@PathVariable Long certId) {
        Map<String, Object> detail = certificateService.getCertificateDetail(certId);
        Resource resource = certificateService.downloadCertificate(certId);

        String fileName = detail.get("volunteerName") + "_" + detail.get("certNo") + ".pdf";

        // 对中文文件名进行URL编码，避免HTTP响应头无效
        String encodedFileName = java.net.URLEncoder.encode(fileName, java.nio.charset.StandardCharsets.UTF_8).replaceAll("\\+", "%20");

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedFileName)
                .body(resource);
    }

    @Operation(summary = "获取证书详情", description = "查看指定证书的详细信息")
    @GetMapping("/{certId}")
    public Result<Map<String, Object>> getCertificateDetail(@PathVariable Long certId) {
        return Result.success(certificateService.getCertificateDetail(certId));
    }
}
