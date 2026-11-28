package com.campus.trade;

public class LoginSession {
    private long currentUserId;          // 当前登录用户，0 = 未登录

    public boolean isLoggedIn() { return currentUserId != 0; }
    public void login(User user)      { this.currentUserId = user.getId(); }
    public void logout()              { this.currentUserId = 0; }
    public long getCurrentUser()      { return currentUserId; }
}
