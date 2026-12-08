package com.shiguang.takeout.common;

public enum ResultCode {
    SUCCESS(200, "成功"),
    PARAM_ERROR(400, "参数错误"),
    LOGIN_FAILED(4001, "账号或密码错误"),
    LOCKED(4002, "账号已被锁定"),
    ERROR(500, "服务器内部错误");

    private final Integer code;
    private final String msg;

    ResultCode(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public Integer getCode() { return code; }
    public String getMsg() { return msg; }
}