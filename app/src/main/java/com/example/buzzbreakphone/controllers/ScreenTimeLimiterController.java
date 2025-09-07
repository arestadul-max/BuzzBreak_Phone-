package com.example.buzzbreakphone.controllers;

import android.content.Context;
import android.content.Intent;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;

import com.example.buzzbreakphone.LimitReachedActivity;
import com.example.buzzbreakphone.models.ScreenTimeLimiterModel;

/**
 * Controller class for handling screen time limiter functionality.
 * Coordinates between the view and the model for screen time limiting features.
 */
public class ScreenTimeLimiterController {
    private ScreenTimeLimiterModel model;
    private Context context;
    private CountDownTimer countDownTimer;
    
    public ScreenTimeLimiterController(Context context) {
        this.context = context;
        this.model = new ScreenTimeLimiterModel(context);
    }
    
    /**
     * Initialize the controller and its model
     */
    public void initialize() {
        model.initialize();
    }
    
    /**
     * Clean up resources
     */
    public void cleanup() {
        // Cancel the countdown timer if it exists
        if (countDownTimer != null) {
            countDownTimer.cancel();
            countDownTimer = null;
        }
        model.cleanup();
    }
    
    /**
     * Check if the screen time limiter is enabled
     */
    public boolean isEnabled() {
        return model.isEnabled();
    }
    
    /**
     * Enable or disable the screen time limiter
     */
    public void setEnabled(boolean enabled) {
        model.setEnabled(enabled);
    }
    
    /**
     * Get the daily limit in minutes
     */
    public int getLimitMinutes() {
        return model.getLimitMinutes();
    }
    
    /**
     * Set the daily limit in minutes
     */
    public void setLimitMinutes(int minutes) {
        model.setLimitMinutes(minutes);
    }
    
    // Schedule-related methods removed as requested
    
    /**
     * Check if strict mode is enabled
     */
    public boolean isStrictMode() {
        return model.isStrictMode();
    }
    
    /**
     * Enable or disable strict mode
     */
    public void setStrictMode(boolean strict) {
        model.setStrictMode(strict);
    }
    
    /**
     * Get the snooze duration in minutes
     */
    public int getSnoozeDuration() {
        return model.getSnoozeDuration();
    }
    
    /**
     * Set the snooze duration in minutes
     */
    public void setSnoozeDuration(int minutes) {
        model.setSnoozeDuration(minutes);
    }
    
    /**
     * Get the snooze cooldown in hours
     */
    public int getSnoozeCooldown() {
        return model.getSnoozeCooldown();
    }
    
    /**
     * Set the snooze cooldown in hours
     */
    public void setSnoozeCooldown(int hours) {
        model.setSnoozeCooldown(hours);
    }
    
    /**
     * Get today's usage in seconds
     */
    public long getTodayUsageSeconds() {
        return model.getTodayUsageSeconds();
    }
    
    /**
     * Add usage time
     */
    public void addUsageSeconds(long seconds) {
        model.addUsageSeconds(seconds);
    }
    
    /**
     * Check if the limit has been reached
     */
    public boolean isLimitReached() {
        return model.isLimitReached();
    }
    
    /**
     * Check if snooze is available
     */
    public boolean isSnoozeAvailable() {
        return model.isSnoozeAvailable();
    }
    
    /**
     * Use snooze
     */
    public void useSnooze() {
        model.useSnooze();
    }
    
    /**
     * Cancel the time limiter for the current session
     * This temporarily disables the limiter until the next day
     */
    public void cancelLimiter() {
        model.cancelLimiter();
    }
    
    /**
     * Check if the limiter has been canceled for today
     */
    public boolean isLimiterCanceledForToday() {
        return model.isLimiterCanceledForToday();
    }
    
    /**
     * Get remaining time in seconds before limit is reached
     */
    public long getRemainingSeconds() {
        if (!isEnabled()) return Long.MAX_VALUE;
        
        long todayUsage = getTodayUsageSeconds();
        long limitSeconds = getLimitMinutes() * 60L;
        
        return Math.max(0, limitSeconds - todayUsage);
    }
    
    /**
     * Check if calm mode is available
     */
    public boolean isCalmModeAvailable() {
        return model.isCalmModeAvailable();
    }
    
    /**
     * Get the calm mode duration in minutes
     */
    public int getCalmModeDuration() {
        return model.getCalmModeDuration();
    }
    
    /**
     * Start countdown timer for the daily limit
     * When countdown finishes, it will automatically start the LimitReachedActivity
     */
    public void startCountdown(int limitMinutes) {
        // Cancel any existing timer
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        
        // Convert minutes to milliseconds
        long countdownMillis = limitMinutes * 60 * 1000L;
        
        // Create and start a new countdown timer
        countDownTimer = new CountDownTimer(countdownMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                // Update could be used to show remaining time if needed
            }
            
            @Override
            public void onFinish() {
                // When countdown finishes, start the LimitReachedActivity
                new Handler(Looper.getMainLooper()).post(() -> {
                    Intent intent = new Intent(context, LimitReachedActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(intent);
                });
            }
        }.start();
    }
}