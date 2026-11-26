package com.comp2000hk.bookingx.model;

public final class UserAccount {
    public final String email;
    public final String displayName;
    public final Role role;

    public UserAccount(String email, String displayName, Role role) {
        this.email = email;
        this.displayName = displayName;
        this.role = role;
    }
}
