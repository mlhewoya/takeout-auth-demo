package com.shiguang.takeout.common;

// 修改 BusinessException.java
public class BusinessException extends RuntimeException {
    private Integer code;

    public BusinessException(String message) {
        super(message);
        this.code = 4001; // 默认业务错误
    }

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }
    public Integer getCode() { return code; }
}