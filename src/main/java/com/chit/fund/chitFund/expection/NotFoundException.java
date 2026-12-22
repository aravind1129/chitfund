package com.chit.fund.chitFund.expection;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}