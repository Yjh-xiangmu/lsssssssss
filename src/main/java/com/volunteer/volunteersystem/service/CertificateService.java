package com.volunteer.volunteersystem.service;

import com.volunteer.volunteersystem.Entity.Certificate;
import org.springframework.core.io.Resource;

import java.util.List;
import java.util.Map;

public interface CertificateService {

    Certificate generateCertificate(Long enrollmentId);

    List<Map<String, Object>> getVolunteerCertificates(Long volunteerId);

    Map<String, Object> getCertificateDetail(Long certId);

    Resource downloadCertificate(Long certId);

    boolean hasCertificate(Long enrollmentId);

    void checkAndGenerateCertificate(Long enrollmentId);
}
