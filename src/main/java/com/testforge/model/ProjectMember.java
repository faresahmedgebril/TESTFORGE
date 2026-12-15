package com.testforge.model;

public record ProjectMember(long userId, String fullName, String email,
                            String projectRole, String joinedAt) {
}
