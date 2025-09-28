package com.liimou.healthmanager.common;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 通用返回类
 * @param <T> 返回数据类型
 */
@Data
@NoArgsConstructor
public class Result<T> {

    /**
     * 状态码：200 成功，非200 失败
     */
    private Integer code;

    /**
     * 返回信息
     */
    private String message;

    /**
     * 返回数据
     */
    private T data;

    /**
     * 私有构造，防止外部直接 new
     */
    private Result(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> Result<T> error(ResultCodeEnum resultCode) {
        return new Result<>(resultCode.getCode(), resultCode.getMessage(), null);
    }

    /**
     * 成功 - 无数据
     */
    public static <T> Result<T> success() {
        return new Result<>(200, "操作成功", null);
    }

    /**
     * 成功 - 有数据
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "操作成功", data);
    }

    /**
     * 成功 - 自定义消息
     */
    public static <T> Result<T> success(String message, T data) {
        return new Result<>(200, message, data);
    }

    /**
     * 失败 - 默认消息
     */
    public static <T> Result<T> error() {
        return new Result<>(500, "操作失败", null);
    }

    /**
     * 失败 - 自定义消息
     */
    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, null);
    }

    /**
     * 失败 - 自定义状态码和消息
     */
    public static <T> Result<T> error(Integer code, String message) {
        return new Result<>(code, message, null);
    }

    /**
     * 设置状态码
     */
    public Result<T> setCode(Integer code) {
        this.code = code;
        return this;
    }

    /**
     * 设置消息
     */
    public Result<T> setMessage(String message) {
        this.message = message;
        return this;
    }

    /**
     * 设置数据
     */
    public Result<T> setData(T data) {
        this.data = data;
        return this;
    }
}
