package com.volunteer.volunteersystem.service;

public interface EmailService {

    void sendEmailCode(String email);

    boolean verifyEmailCode(String email, String code);
}
