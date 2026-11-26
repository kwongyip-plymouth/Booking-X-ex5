package com.comp2000hk.bookingx.data;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import com.comp2000hk.bookingx.model.UserAccount;
import com.comp2000hk.bookingx.ui.LoginActivity;

public final class Session {
    private static final String PREFS = "booking_x_session";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_REMEMBERED = "remembered";

    private static UserAccount current;

    private Session() {
    }

    public static void signIn(Context context, UserAccount account, boolean remember) {
        current = account;
        prefs(context).edit()
                .putString(KEY_EMAIL, account.email)
                .putString(KEY_REMEMBERED, remember ? account.email : null)
                .apply();
    }

    public static void signOut(Context context) {
        current = null;
        prefs(context).edit().remove(KEY_EMAIL).apply();
    }

    public static String rememberedUsername(Context context) {
        return prefs(context).getString(KEY_REMEMBERED, null);
    }

    public static UserAccount current(Context context) {
        if (current != null) {
            return current;
        }
        String email = prefs(context).getString(KEY_EMAIL, null);
        current = Accounts.find(email);
        return current;
    }

    public static UserAccount require(Activity activity) {
        UserAccount user = current(activity);
        if (user == null) {
            Intent intent = new Intent(activity, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            activity.startActivity(intent);
            activity.finish();
        }
        return user;
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
/*
  No password needed for this demo.
 */