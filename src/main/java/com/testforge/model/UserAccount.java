package com.testforge.model;
public record UserAccount(long userId, String fullName, String email, String passwordHash,
                          String globalRole, String accountStatus) { }
