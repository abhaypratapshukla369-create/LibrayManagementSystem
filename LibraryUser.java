package com.library.model;

// Abstraction: common user data and behavior are defined here.
public abstract class LibraryUser {
    private int id;
    private String name;

    protected LibraryUser(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public abstract String getRole();
}
