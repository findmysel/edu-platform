package com.edu.common.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    FAIL(500, "操作失败"),

    // 认证相关 1001-1099
    UNAUTHORIZED(1001, "未登录或Token已过期"),
    FORBIDDEN(1002, "无权限访问"),
    TOKEN_INVALID(1003, "Token无效"),
    TOKEN_EXPIRED(1004, "Token已过期"),
    LOGIN_FAIL(1005, "用户名或密码错误"),
    ACCOUNT_DISABLED(1006, "账号已被禁用"),

    // 参数相关 1101-1199
    PARAM_ERROR(1101, "参数错误"),
    PARAM_MISSING(1102, "参数缺失"),

    // 用户相关 2001-2099
    USER_NOT_FOUND(2001, "用户不存在"),
    USER_ALREADY_EXISTS(2002, "用户已存在"),
    PHONE_ALREADY_EXISTS(2003, "手机号已注册"),
    OLD_PASSWORD_ERROR(2004, "原密码错误"),

    // 直播相关 3001-3099
    LIVE_ROOM_NOT_FOUND(3001, "直播间不存在"),
    LIVE_ROOM_NOT_STARTED(3002, "直播间未开始"),
    LIVE_ROOM_ALREADY_STARTED(3003, "直播间已开始"),
    LIVE_ROOM_ENDED(3004, "直播间已结束"),

    // 互动相关 4001-4099
    QUIZ_NOT_FOUND(4001, "答题活动不存在"),
    QUIZ_ALREADY_ANSWERED(4002, "已经作答"),
    MIC_REQUEST_LIMIT(4003, "连麦人数已满"),

    // 资源相关 5001-5099
    RESOURCE_NOT_FOUND(5001, "资源不存在"),
    UPLOAD_FAIL(5002, "上传失败"),
    FILE_TYPE_NOT_SUPPORTED(5003, "不支持的文件类型"),

    // 系统相关 9001-9099
    SYSTEM_ERROR(9001, "系统内部错误"),
    SERVICE_UNAVAILABLE(9002, "服务不可用");

    private final Integer code;
    private final String message;
}
