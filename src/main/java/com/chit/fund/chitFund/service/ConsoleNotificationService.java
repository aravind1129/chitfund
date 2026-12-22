package com.chit.fund.chitFund.service;

import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ConsoleNotificationService implements NotificationService {
    @Override
    public void sendOtp(String phone, String code) {
        log.warn("DEV ONLY - OTP for {} is {}", phone, code); // replace with a real SMS provider
    }

    @Override
    public void send(String phone, String message) {
        log.warn("DEV ONLY - SMS to {}: {}", phone, message); // replace with a real SMS provider
    }
}