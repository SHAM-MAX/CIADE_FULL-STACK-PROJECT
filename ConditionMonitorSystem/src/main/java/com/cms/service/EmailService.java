package com.cms.service;

public interface EmailService {

    void sendPasswordResetOtp(String email, String otp);
}
