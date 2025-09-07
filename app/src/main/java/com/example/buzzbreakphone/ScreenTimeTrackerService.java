package com.example.buzzbreakphone;

import android.app.Service;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;

import com.example.buzzbreakphone.controllers.ScreenTimeLimiterController;

/**
 * Service to track screen time in the background.
 * Monitors when the app is in the foreground and updates usage time.
 */
public class ScreenTimeTrackerService extends Service {
    private static final String TAG = "ScreenTimeTracker";
    private static final int UPDATE_INTERVAL = 1000; // 1 second
    
    private ScreenTimeLimiterController controller;
    private Handler handler;
    private Runnable updateRunnable;
    private boolean isTracking = false;
    private long lastUpdateTime = 0;
    
    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "ScreenTimeTrackerService created");
        controller = new ScreenTimeLimiterController(this);
        controller.initialize();
        
        handler = new Handler();
        updateRunnable = new Runnable() {
            @Override
            public void run() {
                updateScreenTime();
                if (isTracking) {
                    handler.postDelayed(this, UPDATE_INTERVAL);
                }
            }
        };
    }
    
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "ScreenTimeTrackerService started");
        startTracking();
        // Restart service if killed
        return START_STICKY;
    }
    
    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "ScreenTimeTrackerService destroyed");
        stopTracking();
        if (controller != null) {
            controller.cleanup();
        }
    }
    
    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null; // Not binding service
    }
    
    private void startTracking() {
        if (!isTracking) {
            isTracking = true;
            lastUpdateTime = System.currentTimeMillis();
            handler.post(updateRunnable);
            Log.d(TAG, "Started tracking screen time");
        }
    }
    
    private void stopTracking() {
        if (isTracking) {
            isTracking = false;
            handler.removeCallbacks(updateRunnable);
            Log.d(TAG, "Stopped tracking screen time");
        }
    }
    
    private void updateScreenTime() {
        if (controller.isEnabled()) {
            long currentTime = System.currentTimeMillis();
            long elapsedSeconds = (currentTime - lastUpdateTime) / 1000;
            
            if (elapsedSeconds > 0) {
                controller.addUsageSeconds(elapsedSeconds);
                lastUpdateTime = currentTime;
                
                // Check if limit has been reached
                if (controller.isLimitReached()) {
                    // Show limit reached activity
                    Intent intent = new Intent(this, LimitReachedActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                }
            }
        }
    }
    
    // Method to start the service
    public static void startService(android.content.Context context) {
        Intent intent = new Intent(context, ScreenTimeTrackerService.class);
        context.startService(intent);
    }
    
    // Method to stop the service
    public static void stopService(android.content.Context context) {
        Intent intent = new Intent(context, ScreenTimeTrackerService.class);
        context.stopService(intent);
    }
}