package com.campus.trade;

import java.util.function.LongSupplier;

public class UserSession {
    private static final long SESSION_TTL_MILLIS = 30L * 60 * 1000;        // 默认会话存在30分钟

    private final long userId;
    private final long expiresAtMillis;   // 此字段装的是到期时刻

    //默认30分钟会话到期
    public UserSession(long userId) {
        this(userId, SESSION_TTL_MILLIS);
    }

    //默认用系统时钟，传会话存在时间
    public UserSession(long userId, long ttlMillis) {
        this(userId, ttlMillis, System::currentTimeMillis);
    }

    //允许传会话存在时间 以及 时钟
    public UserSession(long userId, long ttlMillis, LongSupplier clock) {
        this.userId = userId;
        this.expiresAtMillis = clock.getAsLong() + ttlMillis;
    }

    public long getUserId() {
        return userId;
    }

    public long getExpiresAtMillis() {
        return expiresAtMillis;
    }

}
