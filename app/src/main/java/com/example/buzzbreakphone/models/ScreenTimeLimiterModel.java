package com.example.buzzbreakphone.models;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.example.buzzbreakphone.DatabaseHelper;
import com.example.buzzbreakphone.controllers.CalmModeController;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Model class for handling screen time limiter functionality.
 * Manages screen time tracking, limits, and related settings.
 */
public class ScreenTimeLimiterModel extends BaseModel {
    private static final String TAG = "ScreenTimeLimiterModel";
    private static final String PREFS_NAME = "screen_time_limiter_prefs";
    private static final String KEY_ENABLED = "enabled";
    private static final String KEY_LIMIT_MINUTES = "limit_minutes";
    // Schedule keys removed as requested
    private static final String KEY_STRICT_MODE = "strict_mode";
    private static final String KEY_SNOOZE_DURATION = "snooze_duration";
    private static final String KEY_SNOOZE_COOLDOWN = "snooze_cooldown";
    private static final String KEY_LAST_SNOOZE_DATE = "last_snooze_date";
    
    private SharedPreferences prefs;
    private DatabaseHelper dbHelper;
    private CalmModeController calmModeController;
    
    public ScreenTimeLimiterModel(Context context) {
        super(context);
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        dbHelper = new DatabaseHelper(context);
        calmModeController = new CalmModeController(context);
        calmModeController.initialize();
    }
    
    @Override
    public void initialize() {
        // No initialization needed
    }
    
    @Override
    public void cleanup() {
        if (calmModeController != null) {
            calmModeController.cleanup();
        }
    }
    
    /**
     * Check if the screen time limiter is enabled
     */
    public boolean isEnabled() {
        return prefs.getBoolean(KEY_ENABLED, false);
    }
    
    /**
     * Enable or disable the screen time limiter
     */
    public void setEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply();
    }
    
    /**
     * Get the daily limit in minutes
     */
    public int getLimitMinutes() {
        return prefs.getInt(KEY_LIMIT_MINUTES, 60); // Default 60 minutes
    }
    
    /**
     * Set the daily limit in minutes
     */
    public void setLimitMinutes(int minutes) {
        prefs.edit().putInt(KEY_LIMIT_MINUTES, minutes).apply();
    }
    
    // Schedule-related methods removed as requested
    
    /**
     * Check if strict mode is enabled
     */
    public boolean isStrictMode() {
        return prefs.getBoolean(KEY_STRICT_MODE, false);
    }
    
    /**
     * Enable or disable strict mode
     */
    public void setStrictMode(boolean strict) {
        prefs.edit().putBoolean(KEY_STRICT_MODE, strict).apply();
    }
    
    /**
     * Get the snooze duration in minutes
     */
    public int getSnoozeDuration() {
        return prefs.getInt(KEY_SNOOZE_DURATION, 5); // Default 5 minutes
    }
    
    /**
     * Set the snooze duration in minutes
     */
    public void setSnoozeDuration(int minutes) {
        prefs.edit().putInt(KEY_SNOOZE_DURATION, minutes).apply();
    }
    
    /**
     * Get the snooze cooldown in hours
     */
    public int getSnoozeCooldown() {
        return prefs.getInt(KEY_SNOOZE_COOLDOWN, 24); // Default 24 hours
    }
    
    /**
     * Set the snooze cooldown in hours
     */
    public void setSnoozeCooldown(int hours) {
        prefs.edit().putInt(KEY_SNOOZE_COOLDOWN, hours).apply();
    }
    
    /**
     * Get today's usage in seconds
     */
    public long getTodayUsageSeconds() {
        return dbHelper.getTodayScreenTime();
    }
    
    /**
     * Add usage time for today
     */
    public void addUsageSeconds(long seconds) {
        long current = getTodayUsageSeconds();
        dbHelper.addTodayScreenTime(current + seconds);
        
        // Check if user is eligible for reward
        checkAndAwardRewards(seconds);
    }
    
    /**
     * Check if the limit has been reached for today
     */
    public boolean isLimitReached() {
        if (!isEnabled()) return false;
        
        // Check if limiter has been canceled for today
        if (isLimiterCanceledForToday()) return false;
        
        // Check if we're within the active schedule
        if (!isWithinSchedule()) return false;
        
        long todayUsage = getTodayUsageSeconds();
        long limitSeconds = getLimitMinutes() * 60L;
        
        return todayUsage >= limitSeconds;
    }
    
    /**
     * Check if we're within the active schedule
     * Schedule functionality has been removed, so this always returns true if enabled
     */
    private boolean isWithinSchedule() {
        return isEnabled();
    }
    
    /**
     * Check if snooze is available (not used today)
     */
    public boolean isSnoozeAvailable() {
        long lastSnoozeDate = prefs.getLong(KEY_LAST_SNOOZE_DATE, 0);
        long today = getTodayDateKey();
        
        // Check if snooze was used today
        if (lastSnoozeDate == today) {
            return false;
        }
        
        // Check cooldown period
        int cooldownHours = getSnoozeCooldown();
        long cooldownMillis = cooldownHours * 60 * 60 * 1000L;
        long timeSinceLastSnooze = System.currentTimeMillis() - (lastSnoozeDate * 24 * 60 * 60 * 1000L);
        
        return timeSinceLastSnooze >= cooldownMillis;
    }
    
    /**
     * Use snooze for today
     */
    public void useSnooze() {
        prefs.edit().putLong(KEY_LAST_SNOOZE_DATE, getTodayDateKey()).apply();
    }
    
    /**
     * Cancel the time limiter for the current session
     * This temporarily disables the limiter until the next day
     */
    public void cancelLimiter() {
        // Store the current date to remember we've canceled for today
        prefs.edit().putLong("limiter_canceled_date", getTodayDateKey()).apply();
    }
    
    /**
     * Check if the limiter has been canceled for today
     */
    public boolean isLimiterCanceledForToday() {
        long canceledDate = prefs.getLong("limiter_canceled_date", 0);
        return canceledDate == getTodayDateKey();
    }
    
    /**
     * Reset daily usage at midnight
     */
    public void resetDailyUsageIfNeeded() {
        // This would typically be called by a background service or receiver
        // For now, we'll check if it's a new day each time we access usage
        // In a real implementation, this would be handled by a daily alarm
    }
    
    /**
     * Get today's date as a key (days since epoch)
     */
    private long getTodayDateKey() {
        return System.currentTimeMillis() / (24 * 60 * 60 * 1000L);
    }
    
    /**
     * Check if calm mode is available and enabled
     */
    public boolean isCalmModeAvailable() {
        return calmModeController.isEnabled();
    }
    
    /**
     * Get the calm mode duration in minutes
     */
    public int getCalmModeDuration() {
        return calmModeController.getDurationMinutes();
    }
    
    /**
     * Check and award rewards for usage reduction
     */
    private void checkAndAwardRewards(long secondsUsed) {
        // In a real implementation, we would compare with baseline usage
        // For now, we'll just award points for any usage (to demonstrate the concept)
        if (secondsUsed > 0) {
            // Award 1 point per minute of usage (this is just for demonstration)
            // In a real implementation, we would award points for reduction
            int points = (int) (secondsUsed / 60);
            if (points > 0) {
                dbHelper.addPointsToWallet(points);
                dbHelper.addReward("Screen Time Usage", points);
            }
        }
    }
}