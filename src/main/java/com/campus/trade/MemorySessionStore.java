package com.campus.trade;

//Map，sessionId作为key，userId和过期时间作为value

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.LongSupplier;

public class MemorySessionStore {
    private Map<String, UserSession> sessionMap = new HashMap<>();
    private final LongSupplier clock;

    // 1. 默认无参构造：生产环境用系统真实时钟
    public MemorySessionStore() {
        this(System::currentTimeMillis);
    }

    // 2. 测试注入假时钟的构造
    public MemorySessionStore(LongSupplier clock) {
        this.clock = clock;
    }


    //Store 负责构造 Session（保证时钟同源，封装性好）
    public String createSession(long userId) {
        return createSession( new UserSession(userId, 30L * 60 * 1000, clock) );
    }

    /*
    真实业务推荐：Store.createSession(userId, ttl) 内部用 this.clock 造 Session
    此重载方法无法做到自动同源，封装性略差
     */
    public String createSession(UserSession userSession) {
        String sessionId = UUID.randomUUID().toString();
        sessionMap.put(sessionId, userSession);
        return sessionId;
    }


    /*
        查找前，会话过期后会被自动移除并返回 null
     */
    public Long findUserId(String sessionId) {
        UserSession userSession = sessionMap.get(sessionId);
        if(userSession == null){
            return null;
        }
        if(clock.getAsLong() >= userSession.getExpiresAtMillis()){   //用>=，到点即失效
        // 这是惰性删除：只有人来查才清，发出去再没人用的过期条目会一直占着内存。
            sessionMap.remove(sessionId);
            return null;
        }

        return userSession.getUserId();
    }

    //根据会话id踢掉单个会话（登出）
    public void invalidate(String sessionId) {
        sessionMap.remove(sessionId);
    }

    //踢掉某用户所有会话（改密码时用）
    public void invalidateAll(long userId) {
        // 使用 entrySet().removeIf()
        // 括号里面的条件：删除value里和userId一致的元素
        sessionMap.entrySet().removeIf(entry -> entry.getValue().getUserId() == userId);
    }

}
