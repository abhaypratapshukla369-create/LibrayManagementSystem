package com.library.model;

// Inheritance + method overriding.
public class Admin extends LibraryUser {
    public Admin(int id, String name) {
        super(id, name);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }
}
