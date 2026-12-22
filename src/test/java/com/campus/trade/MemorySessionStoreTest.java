package com.campus.trade;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MemorySessionStoreTest {
    @Test
    @DisplayName("创建会话成功拿到id，不存在的 id返回 null")
    void findUserId_success() {
        MemorySessionStore memorySessionStore = new MemorySessionStore();
        String sessionId = memorySessionStore.createSession(1);
        assertEquals(1, memorySessionStore.findUserId(sessionId));
        assertNull(memorySessionStore.findUserId("aaa"));
    }

    @Test
    @DisplayName("invalidate(id) 之后findUserId返回 null")
    void invalidate_returnNull() {
        MemorySessionStore memorySessionStore = new MemorySessionStore();
        String sessionId = memorySessionStore.createSession(1);
        assertEquals(1, memorySessionStore.findUserId(sessionId));
        memorySessionStore.invalidate(sessionId);
        assertNull(memorySessionStore.findUserId(sessionId));
    }

    @Test
    @DisplayName("同一用户两个会话，invalidateAll(1) 后两个都没了")
    void invalidateAllWithOne_removesBothSessionsOfSameUser() {
        MemorySessionStore memorySessionStore = new MemorySessionStore();
        String sessionId1_1 = memorySessionStore.createSession(1);
        String sessionId1_2 = memorySessionStore.createSession(1);
        String sessionId2_1 = memorySessionStore.createSession(2);

        memorySessionStore.invalidateAll(1);
        assertNull(memorySessionStore.findUserId(sessionId1_1));
        assertNull(memorySessionStore.findUserId(sessionId1_2));

        assertNotNull(memorySessionStore.findUserId(sessionId2_1));
    }

}
