package com.findit.common.model;

/**
 * Shared representation of an authenticated FindIT user.
 * Intentionally excludes password and password hash so credentials never leave the server.
 */
public class User {

    private final int id;
    private final String name;
    private final String email;
    private final String createdAt;

    public User(int id, String name, String email, String createdAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
