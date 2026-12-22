package com.chit.fund.chitFund.service;

public interface NotificationService {
    void sendOtp(String phone, String code);

    void send(String phone, String message);
}
