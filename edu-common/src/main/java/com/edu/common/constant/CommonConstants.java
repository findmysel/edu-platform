package com.edu.common.constant;

public class CommonConstants {

    public static final String TOKEN_HEADER = "Authorization";
    public static final String TOKEN_PREFIX = "Bearer ";

    // 用户角色
    public static final String ROLE_STUDENT = "STUDENT";
    public static final String ROLE_TEACHER = "TEACHER";
    public static final String ROLE_ADMIN = "ADMIN";

    // Redis Key前缀
    public static final String REDIS_USER_TOKEN = "user:token:";
    public static final String REDIS_USER_INFO = "user:info:";
    public static final String REDIS_LIVE_ROOM = "live:room:";
    public static final String REDIS_LIVE_ONLINE = "live:online:";
    public static final String REDIS_QUIZ_ANSWER = "quiz:answer:";
    public static final String REDIS_CAPTCHA = "captcha:";

    // 直播间状态
    public static final Integer LIVE_STATUS_NOT_STARTED = 0;
    public static final Integer LIVE_STATUS_LIVING = 1;
    public static final Integer LIVE_STATUS_ENDED = 2;

    // 分页默认值
    public static final Integer DEFAULT_PAGE_NUM = 1;
    public static final Integer DEFAULT_PAGE_SIZE = 10;
}
