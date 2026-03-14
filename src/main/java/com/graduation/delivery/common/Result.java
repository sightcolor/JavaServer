package com.graduation.delivery.common;

import lombok.Data;

/**
 * 全局统一 JSON 返回格式
 * 根据《Java端接口文档》设计
 */
@Data
public class Result<T> {
    private Integer code;
    private String message;
    private T data;

    private Result(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    // 成功返回（无数据）
    public static <T> Result<T> success() {
        return new Result<>(200, "success", null);
    }

    // 成功返回（带数据）
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "success", data);
    }

    // 失败返回
    public static <T> Result<T> error(Integer code, String message) {
        return new Result<>(code, message, null);
    }
}
