package com.cursosent.inventario;

public class User {
    private String id;
    private String fullName;
    private String lastName;
    private String email;
    private String userType;
    private long createdAt;

    public User() {

    }

    public User(String id, String fullName, String lastName, String email, String userType) {
        this.id = id;
        this.fullName = fullName;
        this.lastName = lastName;
        this.email = email;
        this.userType = userType;
        this.createdAt = System.currentTimeMillis();
    }

    // Getters
    public String getId() { return id; }
    public String getFullName() { return fullName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public String getUserType() { return userType; }
    public long getCreatedAt() { return createdAt; }

    // Setters
    public void setId(String id) { this.id = id; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public void setEmail(String email) { this.email = email; }
    public void setUserType(String userType) { this.userType = userType; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}

