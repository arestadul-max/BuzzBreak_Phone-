package com.example.buzzbreakphone;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.buzzbreakphone.controllers.ScreenTimeLimiterController;

/**
 * Utility class to manage screen time tracking.
 * Registers activity lifecycle callbacks to track when the app is in foreground.
 */
public class ScreenTimeUtils {
    private static final String TAG = "ScreenTimeUtils";
    
    private static ScreenTimeUtils instance;
    private Application application;
    private ScreenTimeLimiterController controller;
    private boolean isForeground = false;
    private int foregroundActivityCount = 0;
    
    private ScreenTimeUtils(Application application) {
        this.application = application;
        this.controller = new ScreenTimeLimiterController(application);
        registerActivityLifecycleCallbacks();
    }
    
    public static synchronized ScreenTimeUtils getInstance(Application application) {
        if (instance == null) {
            instance = new ScreenTimeUtils(application);
        }
        return instance;
    }
    
    private void registerActivityLifecycleCallbacks() {
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {}
            
            @Override
            public void onActivityStarted(@NonNull Activity activity) {
                foregroundActivityCount++;
                if (!isForeground && foregroundActivityCount > 0) {
                    isForeground = true;
                    onAppForeground();
                }
            }
            
            @Override
            public void onActivityResumed(@NonNull Activity activity) {}
            
            @Override
            public void onActivityPaused(@NonNull Activity activity) {}
            
            @Override
            public void onActivityStopped(@NonNull Activity activity) {
                foregroundActivityCount--;
                if (isForeground && foregroundActivityCount <= 0) {
                    isForeground = false;
                    onAppBackground();
                }
            }
            
            @Override
            public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {}
            
            @Override
            public void onActivityDestroyed(@NonNull Activity activity) {}
        });
    }
    
    private void onAppForeground() {
        Log.d(TAG, "App moved to foreground");
        // Start the screen time tracking service
        ScreenTimeTrackerService.startService(application);
    }
    
    private void onAppBackground() {
        Log.d(TAG, "App moved to background");
        // Stop the screen time tracking service
        ScreenTimeTrackerService.stopService(application);
    }
    
    /**
     * Check if the app has reached its screen time limit
     * This method can be called from activities to check if they should show the limit reached screen
     */
    public boolean isLimitReached() {
        return controller.isLimitReached();
    }
    
    /**
     * Show the limit reached activity if the limit has been reached
     */
    public void checkAndEnforceLimit(Activity activity) {
        if (controller.isEnabled() && controller.isLimitReached()) {
            // Show limit reached activity
            android.content.Intent intent = new android.content.Intent(activity, LimitReachedActivity.class);
            intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK | 
                          android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP);
            activity.startActivity(intent);
            activity.finish();
        }
    }
}