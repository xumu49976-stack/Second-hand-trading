package com.campus.trade;

public class UserSession {
    private static final long SESSION_TTL_MILLIS = 30L * 60 * 1000;

    private final long userId;
    private final long expiresAtMillis;   // 此字段装的是到期时刻

    //默认有效期30分钟的会话的构造方法
    public UserSession(long userId) {
        this(userId, SESSION_TTL_MILLIS);
    }

    //自定义会话的有效期
    public UserSession(long userId, long ttlMillis) {
        this.userId = userId;
        this.expiresAtMillis = System.currentTimeMillis() + ttlMillis;
    }

    public long getUserId() {
        return userId;
    }

    public long getExpiresAtMillis() {
        return expiresAtMillis;
    }

}
