package com.shiguang.takeout.common;

public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}