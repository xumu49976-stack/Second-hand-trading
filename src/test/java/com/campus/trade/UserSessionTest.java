package com.campus.trade;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

public class UserSessionTest {
    @Test
    @DisplayName("自定义 ttlMillis 能正确算出到期时刻")
    void customTtlMillis_calculatesCorrectExpireTime() {
        UserSession userSession = new UserSession(1, 60000);
        long exceptionTime = System.currentTimeMillis() + 60000;
        assertEquals(exceptionTime, userSession.getExpiresAtMillis(), 1000);
    }

    @Test
    @DisplayName("默认 TTL 是 30 分钟")
    void should_calculate_correct_expire_time_for_custom_ttl() {
        UserSession userSession = new UserSession(1);
        long exceptionTime = System.currentTimeMillis() + 30L * 60 * 1000;
        assertEquals(exceptionTime, userSession.getExpiresAtMillis(), 1000);
    }

    @Test
    @DisplayName("会话过期后应被移除并返回 null")
    void sessionExpired_shouldBeRemovedAndReturnNull() {
        AtomicLong now = new AtomicLong(1000);
        MemorySessionStore store = new MemorySessionStore(now::get);

        // 传一个极短的 TTL：10ms
        UserSession session = new UserSession(1, 10L, now::get);
        String sessionId = store.createSession(session);

        // 直接跳到过期时刻
        now.addAndGet(1011L);

        // 断言过期返回 null
        assertNull(store.findUserId(sessionId));
    }
    @Test
    @DisplayName("Store 负责构造 Session（保证时钟同源) 的前提下会话过期后应被移除并返回 null")
    void sessionExpired_shouldBeRemovedAndReturnNull2() {
        AtomicLong now = new AtomicLong(1000);
        MemorySessionStore store = new MemorySessionStore(now::get);

        // Store 负责构造 Session
        String sessionId = store.createSession(1);

        // 直接跳到过期时刻
        now.addAndGet(1001 + (30L * 60 * 1000) );

        // 断言过期返回 null
        assertNull(store.findUserId(sessionId));
    }

}
