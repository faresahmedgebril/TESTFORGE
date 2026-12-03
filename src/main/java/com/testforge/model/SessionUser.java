package com.testforge.model;
public record SessionUser(long userId, String fullName, String email, String globalRole) {
    public boolean isAdmin() { return "ADMIN".equals(globalRole); }
}
