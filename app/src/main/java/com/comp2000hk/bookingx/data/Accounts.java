package com.comp2000hk.bookingx.data;

import com.comp2000hk.bookingx.model.Role;
import com.comp2000hk.bookingx.model.UserAccount;

public final class Accounts {
    public static final String VINCENT_EMAIL = "vincent@companyx.com";
    public static final UserAccount VINCENT =
            new UserAccount(VINCENT_EMAIL, "Vincent", Role.MANAGER);

    private Accounts() {
    }

    public static UserAccount find(String username) {
        if (username == null) {
            return null;
        }
        if (VINCENT_EMAIL.equalsIgnoreCase(username.trim())) {
            return VINCENT;
        }
        return null;
    }
}
/*
  Only Vincent(Manager) account. No Employee login for this demo.
 */