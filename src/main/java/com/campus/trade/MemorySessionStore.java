package com.campus.trade;

//Map，sessionId作为key，userId和过期时间作为value

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MemorySessionStore {
    private Map<String, UserSession> sessionMap = new HashMap<>();

    /*
    因为 return 一执行，后面的代码不再运行。先 return 或生成后还没 put 就出了岔子），
    调用方拿到的就是一个表里根本不存在的 id，相当于一张空头凭证，后面拿它来查永远查不到。
     */
    public String createSession(long userId) {
        String sessionId = UUID.randomUUID().toString();
        sessionMap.put(sessionId, new UserSession(userId));
        return sessionId;
    }

    public Long findUserId(String sessionId) {
        UserSession userSession = sessionMap.get(sessionId);
        if(userSession == null){
            return null;
        }
        if(System.currentTimeMillis() >= userSession.getExpiresAtMillis()){   //用>=，到点即失效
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
