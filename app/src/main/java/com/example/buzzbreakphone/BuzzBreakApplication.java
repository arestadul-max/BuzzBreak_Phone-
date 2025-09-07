package com.example.buzzbreakphone;

import android.app.Application;
import android.util.Log;

/**
 * Custom Application class for BuzzBreakPhone.
 * Initializes global utilities and services.
 */
public class BuzzBreakApplication extends Application {
    private static final String TAG = "BuzzBreakApplication";
    
    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "BuzzBreakApplication created");
        
        // Initialize screen time tracking utilities
        ScreenTimeUtils.getInstance(this);
    }
}