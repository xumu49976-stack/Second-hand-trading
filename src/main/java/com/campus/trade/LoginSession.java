package com.campus.trade;

public class LoginSession {
    private User currentUser;          // 当前登录用户，null = 未登录

    public boolean isLoggedIn() { return currentUser != null; }
    public void login(User user)      { this.currentUser = user; }
    public void logout()              { this.currentUser = null; }
    public User getCurrentUser()      { return currentUser; }
}
