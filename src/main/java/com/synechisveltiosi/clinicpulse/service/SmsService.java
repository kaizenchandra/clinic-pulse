package com.synechisveltiosi.clinicpulse.service;

public interface SmsService {
    void sendOtp(String mobileNumber, String otp, long validMinutes);
}
