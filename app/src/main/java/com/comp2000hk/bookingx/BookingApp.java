package com.comp2000hk.bookingx;

import android.app.Application;

import com.comp2000hk.bookingx.data.Repository;

public class BookingApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        Repository.get();
    }
}