package com.liimou.healthmanager.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ResultCodeEnum {

    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "请先登录"),
    FORBIDDEN(403, "无权访问"),
    NOT_FOUND(404, "资源不存在"),
    INTERNAL_ERROR(500, "系统异常"),

    // 业务码
    USER_NOT_EXIST(1001, "用户不存在"),
    USER_DISABLED(1002, "用户已被禁用"),
    TOKEN_EXPIRED(1003, "登录已过期，请重新登录"),
    VALIDATION_FAILED(1004, "参数校验失败"),
    OPERATION_FAILED(1005, "操作失败");

    private final Integer code;
    private final String message;
}
