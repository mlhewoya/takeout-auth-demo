package com.shiguang.takeout.common;

import lombok.Data;

@Data
public class Result<T> {
    private Integer code;
    private String msg;
    private T data;

    // 成功（默认 200）
    public static <T> Result<T> success(T data) {
        return build(ResultCode.SUCCESS.getCode(), "登录成功", data);
    }

    // 成功（自定义消息，比如注册成功）
    public static <T> Result<T> success(String msg, T data) {
        return build(ResultCode.SUCCESS.getCode(), msg, data);
    }

    // 失败（传入枚举）
    public static <T> Result<T> error(ResultCode resultCode) {
        return build(resultCode.getCode(), resultCode.getMsg(), null);
    }

    // 失败（自定义消息）
    public static <T> Result<T> error(Integer code, String msg) {
        return build(code, msg, null);
    }

    private static <T> Result<T> build(Integer code, String msg, T data) {
        Result<T> r = new Result<>();
        r.code = code;
        r.msg = msg;
        r.data = data;
        return r;
    }
}