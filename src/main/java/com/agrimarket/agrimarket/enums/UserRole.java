package com.agrimarket.agrimarket.enums;


public enum UserRole {
    FARMER("Farmer"),
    BUYER("Buyer"),
    ADMIN("Admin");

    private final String displayName;

    UserRole(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return this.name();
    }
}
