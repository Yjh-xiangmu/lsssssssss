package com.volunteer.volunteersystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.volunteer.volunteersystem.Entity.Activity;
import com.volunteer.volunteersystem.Entity.Certificate;
import com.volunteer.volunteersystem.Entity.Enrollment;
import com.volunteer.volunteersystem.Entity.User;
import com.volunteer.volunteersystem.mapper.ActivityMapper;
import com.volunteer.volunteersystem.mapper.CertificateMapper;
import com.volunteer.volunteersystem.mapper.EnrollmentMapper;
import com.volunteer.volunteersystem.mapper.UserMapper;
import com.volunteer.volunteersystem.service.CertificateService;
import com.volunteer.volunteersystem.service.NotificationService;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

@Service
public class CertificateServiceImpl implements CertificateService {

    private static final Logger log = LoggerFactory.getLogger(CertificateServiceImpl.class);

    @Autowired
    private CertificateMapper certificateMapper;

    @Autowired
    private EnrollmentMapper enrollmentMapper;

    @Autowired
    private ActivityMapper activityMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private NotificationService notificationService;

    private static final DateTimeFormatter CERT_NO_DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy年MM月dd日");

    @Override
    @Transactional
    public Certificate generateCertificate(Long enrollmentId) {
        Enrollment enrollment = enrollmentMapper.selectById(enrollmentId);
        if (enrollment == null) {
            throw new RuntimeException("报名记录不存在");
        }

        if (enrollment.getRewardStatus() == null || enrollment.getRewardStatus() != 1) {
            throw new RuntimeException("该报名记录尚未结算，无法生成证书");
        }

        if (enrollment.getActualHours() == null || enrollment.getActualHours().doubleValue() <= 0) {
            throw new RuntimeException("服务时长无效，无法生成证书");
        }

        LambdaQueryWrapper<Certificate> existWrapper = new LambdaQueryWrapper<>();
        existWrapper.eq(Certificate::getEnrollmentId, enrollmentId);
        if (certificateMapper.selectCount(existWrapper) > 0) {
            throw new RuntimeException("该报名记录已生成证书");
        }

        Activity activity = activityMapper.selectById(enrollment.getActivityId());
        if (activity == null) {
            throw new RuntimeException("关联活动不存在");
        }

        User volunteer = userMapper.selectById(enrollment.getVolunteerId());
        String volunteerName = (volunteer != null && volunteer.getRealName() != null) ? volunteer.getRealName() : "志愿者";
        String issuerCommunity = (volunteer != null && volunteer.getCommunity() != null) ? volunteer.getCommunity() : "爱心互助社区";

        User organizer = userMapper.selectById(activity.getOrganizerId());
        String organizerName = (organizer != null && organizer.getRealName() != null) ? organizer.getRealName() : "组织者";

        LocalDate serviceDate = enrollment.getSignInTime() != null
                ? enrollment.getSignInTime().toLocalDate()
                : (activity.getActivityStartTime() != null ? activity.getActivityStartTime().toLocalDate() : LocalDate.now());

        Certificate cert = new Certificate();
        cert.setCertNo(generateCertNo());
        cert.setVolunteerId(enrollment.getVolunteerId());
        cert.setEnrollmentId(enrollmentId);
        cert.setActivityId(activity.getId());
        cert.setActivityTitle(activity.getTitle());
        cert.setVolunteerName(volunteerName);
        cert.setOrganizerName(organizerName);
        cert.setIssuerCommunity(issuerCommunity);
        cert.setServiceHours(enrollment.getActualHours());
        cert.setServiceDate(serviceDate);
        cert.setIssueDate(LocalDateTime.now());
        cert.setStatus(0);
        cert.setCreateTime(LocalDateTime.now());

        certificateMapper.insert(cert);

        try {
            byte[] pdfBytes = generatePdf(cert);
            cert.setFilePath("memory://" + cert.getCertNo() + ".pdf");
            cert.setStatus(1);
            certificateMapper.updateById(cert);

            notificationService.sendNotification(
                    enrollment.getVolunteerId(),
                    "服务证书已生成",
                    "您在活动「" + activity.getTitle() + "」的服务证书已生成，编号：" + cert.getCertNo() + "，可前往下载！",
                    "CERTIFICATE_AVAILABLE",
                    activity.getId()
            );
        } catch (Exception e) {
            log.error("证书PDF生成失败: {}", e.getMessage(), e);
        }

        return cert;
    }

    @Override
    public List<Map<String, Object>> getVolunteerCertificates(Long volunteerId) {
        LambdaQueryWrapper<Certificate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Certificate::getVolunteerId, volunteerId)
                .orderByDesc(Certificate::getIssueDate);
        List<Certificate> certs = certificateMapper.selectList(wrapper);

        List<Map<String, Object>> result = new ArrayList<>();
        for (Certificate cert : certs) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", cert.getId());
            map.put("certNo", cert.getCertNo());
            map.put("activityTitle", cert.getActivityTitle());
            map.put("volunteerName", cert.getVolunteerName());
            map.put("organizerName", cert.getOrganizerName());
            map.put("issuerCommunity", cert.getIssuerCommunity());
            map.put("serviceHours", cert.getServiceHours());
            map.put("serviceDate", cert.getServiceDate());
            map.put("issueDate", cert.getIssueDate());
            map.put("status", cert.getStatus());
            result.add(map);
        }
        return result;
    }

    @Override
    public Map<String, Object> getCertificateDetail(Long certId) {
        Certificate cert = certificateMapper.selectById(certId);
        if (cert == null) {
            throw new RuntimeException("证书不存在");
        }

        Map<String, Object> map = new HashMap<>();
        map.put("id", cert.getId());
        map.put("certNo", cert.getCertNo());
        map.put("volunteerId", cert.getVolunteerId());
        map.put("enrollmentId", cert.getEnrollmentId());
        map.put("activityId", cert.getActivityId());
        map.put("activityTitle", cert.getActivityTitle());
        map.put("volunteerName", cert.getVolunteerName());
        map.put("organizerName", cert.getOrganizerName());
        map.put("issuerCommunity", cert.getIssuerCommunity());
        map.put("serviceHours", cert.getServiceHours());
        map.put("serviceDate", cert.getServiceDate());
        map.put("issueDate", cert.getIssueDate());
        map.put("status", cert.getStatus());
        return map;
    }

    @Override
    public Resource downloadCertificate(Long certId) {
        Certificate cert = certificateMapper.selectById(certId);
        if (cert == null) {
            throw new RuntimeException("证书不存在");
        }
        if (cert.getStatus() != 1) {
            throw new RuntimeException("证书尚未生成");
        }

        try {
            byte[] pdfBytes = generatePdf(cert);
            return new ByteArrayResource(pdfBytes);
        } catch (Exception e) {
            throw new RuntimeException("证书PDF生成失败: " + e.getMessage());
        }
    }

    @Override
    public boolean hasCertificate(Long enrollmentId) {
        LambdaQueryWrapper<Certificate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Certificate::getEnrollmentId, enrollmentId);
        return certificateMapper.selectCount(wrapper) > 0;
    }

    @Override
    public void checkAndGenerateCertificate(Long enrollmentId) {
        Enrollment enrollment = enrollmentMapper.selectById(enrollmentId);
        if (enrollment == null) return;

        if (enrollment.getRewardStatus() != null && enrollment.getRewardStatus() == 1
                && enrollment.getActualHours() != null && enrollment.getActualHours().doubleValue() > 0) {
            if (!hasCertificate(enrollmentId)) {
                try {
                    generateCertificate(enrollmentId);
                } catch (Exception e) {
                    log.warn("自动生成证书失败（enrollmentId={}）: {}", enrollmentId, e.getMessage());
                }
            }
        }
    }

    private String generateCertNo() {
        String datePart = LocalDate.now().format(CERT_NO_DATE_FMT);
        LambdaQueryWrapper<Certificate> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(Certificate::getCertNo, "CERT-" + datePart);
        wrapper.orderByDesc(Certificate::getId);
        wrapper.last("LIMIT 1");
        Certificate last = certificateMapper.selectOne(wrapper);

        int seq = 1;
        if (last != null && last.getCertNo() != null) {
            try {
                String seqStr = last.getCertNo().substring(last.getCertNo().lastIndexOf("-") + 1);
                seq = Integer.parseInt(seqStr) + 1;
            } catch (Exception e) {
                seq = 1;
            }
        }

        return String.format("CERT-%s-%04d", datePart, seq);
    }

    private byte[] generatePdf(Certificate cert) throws IOException {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(new PDRectangle(PDRectangle.A4.getHeight(), PDRectangle.A4.getWidth()));
            document.addPage(page);

            PDType0Font font = loadChineseFont(document);

            float pageWidth = page.getMediaBox().getWidth();
            float pageHeight = page.getMediaBox().getHeight();

            try (PDPageContentStream cs = new PDPageContentStream(document, page)) {
                drawBorder(cs, pageWidth, pageHeight);
                drawTitle(cs, font, pageWidth, pageHeight);
                drawContent(cs, font, cert, pageWidth, pageHeight);
                drawFooter(cs, font, cert, pageWidth, pageHeight);
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            document.save(baos);
            return baos.toByteArray();
        }
    }

    private PDType0Font loadChineseFont(PDDocument document) throws IOException {
        // 优先使用TTF单字体文件，避免TTC字体集合解析问题
        String[] fontPaths = {
                "C:/Windows/Fonts/simhei.ttf",      // 黑体 (TTF格式，优先)
                "C:/Windows/Fonts/simsun.ttc",       // 宋体 (TTC备用)
                "C:/Windows/Fonts/msyh.ttc",         // 微软雅黑 (TTC备用)
                "/usr/share/fonts/truetype/wqy/wqy-zenhei.ttc",
                "/usr/share/fonts/truetype/wqy/wqy-microhei.ttc",
                "/System/Library/Fonts/PingFang.ttc"
        };

        for (String path : fontPaths) {
            File fontFile = new File(path);
            if (fontFile.exists()) {
                try {
                    return PDType0Font.load(document, fontFile);
                } catch (Exception e) {
                    log.warn("加载字体 {} 失败: {}", path, e.getMessage());
                }
            }
        }

        // 如果所有字体都失败，抛出异常而不是尝试加载不存在的文件
        throw new IOException("未找到可用的中文字体文件");
    }

    private void drawBorder(PDPageContentStream cs, float w, float h) throws IOException {
        float margin = 40;
        float innerMargin = 50;

        cs.setLineWidth(3);
        cs.addRect(margin, margin, w - 2 * margin, h - 2 * margin);
        cs.stroke();

        cs.setLineWidth(1);
        cs.addRect(innerMargin, innerMargin, w - 2 * innerMargin, h - 2 * innerMargin);
        cs.stroke();

        drawCornerDecorations(cs, margin, w, h);
    }

    private void drawCornerDecorations(PDPageContentStream cs, float margin, float w, float h) throws IOException {
        float size = 15;
        float offset = 2;

        cs.setLineWidth(2);
        float[][] corners = {
                {margin - offset, margin - offset, margin - offset + size, margin - offset, margin - offset, margin - offset + size},
                {w - margin + offset, margin - offset, w - margin + offset - size, margin - offset, w - margin + offset, margin - offset + size},
                {margin - offset, h - margin + offset, margin - offset + size, h - margin + offset, margin - offset, h - margin + offset - size},
                {w - margin + offset, h - margin + offset, w - margin + offset - size, h - margin + offset, w - margin + offset, h - margin + offset - size}
        };

        for (float[] c : corners) {
            cs.moveTo(c[0], c[1]);
            cs.lineTo(c[2], c[3]);
            cs.moveTo(c[0], c[1]);
            cs.lineTo(c[4], c[5]);
            cs.stroke();
        }
    }

    private void drawTitle(PDPageContentStream cs, PDType0Font font, float w, float h) throws IOException {
        float titleY = h - 120;
        float fontSize = 36;

        String title = "\u5fd7\u613f\u8005\u670d\u52a1\u8bc1\u4e66";
        float titleWidth = font.getStringWidth(title) / 1000 * fontSize;
        float titleX = (w - titleWidth) / 2;

        cs.beginText();
        cs.setFont(font, fontSize);
        cs.newLineAtOffset(titleX, titleY);
        cs.showText(title);
        cs.endText();

        float subY = titleY - 35;
        float subFontSize = 14;
        String subtitle = "VOLUNTEER SERVICE CERTIFICATE";
        float subWidth = font.getStringWidth(subtitle) / 1000 * subFontSize;
        float subX = (w - subWidth) / 2;

        cs.beginText();
        cs.setFont(font, subFontSize);
        cs.newLineAtOffset(subX, subY);
        cs.showText(subtitle);
        cs.endText();

        float lineY = subY - 15;
        float lineStartX = w * 0.25f;
        float lineEndX = w * 0.75f;
        cs.setLineWidth(1);
        cs.moveTo(lineStartX, lineY);
        cs.lineTo(lineEndX, lineY);
        cs.stroke();
    }

    private void drawContent(PDPageContentStream cs, PDType0Font font, Certificate cert, float w, float h) throws IOException {
        float contentStartY = h - 230;
        float leftMargin = 120;
        float fontSize = 18;
        float lineHeight = 40;

        String volunteerName = cert.getVolunteerName();
        String activityTitle = cert.getActivityTitle();
        String hoursStr = cert.getServiceHours() + "\u5c0f\u65f6";
        String serviceDateStr = cert.getServiceDate().format(DATE_FMT);

        String line1 = "\u5179\u8bc1\u660e  " + volunteerName + "  \u540c\u5fd7\uff0c\u4e8e " + serviceDateStr;
        drawTextLine(cs, font, fontSize, leftMargin, contentStartY, line1);

        String line2 = "\u53c2\u52a0\u5fd7\u613f\u670d\u52a1\u6d3b\u52a8\u300c" + activityTitle + "\u300d\uff0c";
        drawTextLine(cs, font, fontSize, leftMargin, contentStartY - lineHeight, line2);

        String line3 = "\u7d2f\u8ba1\u670d\u52a1\u65f6\u957f\u4e3a " + hoursStr + "\u3002";
        drawTextLine(cs, font, fontSize, leftMargin, contentStartY - lineHeight * 2, line3);

        float praiseY = contentStartY - lineHeight * 3 - 20;
        float praiseFontSize = 16;
        String praise = "\u7279\u6b64\u8bc1\u660e\uff0c\u4ee5\u5f70\u5176\u5fb7\uff0c\u611f\u8c22\u60a8\u7684\u65e0\u79c1\u5949\u732e\uff01";
        drawTextLine(cs, font, praiseFontSize, leftMargin, praiseY, praise);
    }

    private void drawFooter(PDPageContentStream cs, PDType0Font font, Certificate cert, float w, float h) throws IOException {
        float footerY = 130;
        float rightX = w - 250;
        float fontSize = 14;
        float lineHeight = 25;

        String issueDateStr = cert.getIssueDate().format(DATE_FMT);
        String organizerName = cert.getOrganizerName();
        String issuerCommunity = cert.getIssuerCommunity();

        drawTextLine(cs, font, fontSize, rightX, footerY + lineHeight * 2, "\u9881\u5e03\u65b9\uff1a" + issuerCommunity);
        drawTextLine(cs, font, fontSize, rightX, footerY + lineHeight, "\u53d1\u8bc1\u65e5\u671f\uff1a" + issueDateStr);
        drawTextLine(cs, font, fontSize, rightX, footerY, "\u7ec4\u7ec7\u8005\uff1a" + organizerName);

        float certNoY = 70;
        float certNoFontSize = 11;
        String certNoText = "\u8bc1\u4e66\u7f16\u53f7\uff1a" + cert.getCertNo();
        float certNoWidth = font.getStringWidth(certNoText) / 1000 * certNoFontSize;
        drawTextLine(cs, font, certNoFontSize, (w - certNoWidth) / 2, certNoY, certNoText);
    }

    private void drawTextLine(PDPageContentStream cs, PDType0Font font, float fontSize, float x, float y, String text) throws IOException {
        cs.beginText();
        cs.setFont(font, fontSize);
        cs.newLineAtOffset(x, y);
        cs.showText(text);
        cs.endText();
    }

    private void drawCircle(PDPageContentStream cs, float cx, float cy, float r) throws IOException {
        float k = 0.552284749831f;
        cs.moveTo(cx - r, cy);
        cs.curveTo(cx - r, cy + r * k, cx - r * k, cy + r, cx, cy + r);
        cs.curveTo(cx + r * k, cy + r, cx + r, cy + r * k, cx + r, cy);
        cs.curveTo(cx + r, cy - r * k, cx + r * k, cy - r, cx, cy - r);
        cs.curveTo(cx - r * k, cy - r, cx - r, cy - r * k, cx - r, cy);
        cs.stroke();
    }
}
