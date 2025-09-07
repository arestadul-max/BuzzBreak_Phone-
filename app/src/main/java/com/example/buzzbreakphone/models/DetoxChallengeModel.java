package com.example.buzzbreakphone.models;

import android.content.Context;
import android.util.Log;

import com.example.buzzbreakphone.DatabaseHelper;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Model class for handling weekly detox challenge functionality.
 * Manages challenge participation, progress tracking, and rewards.
 */
public class DetoxChallengeModel extends BaseModel {
    private static final String TAG = "DetoxChallengeModel";
    private static final String PREFS_NAME = "detox_challenge_prefs";
    private static final String KEY_CHALLENGE_ACTIVE = "challenge_active";
    private static final String KEY_CHALLENGE_START_DATE = "challenge_start_date";
    private static final String KEY_BASELINE_MINUTES = "baseline_minutes";
    private static final String KEY_GOAL_PERCENTAGE = "goal_percentage";
    private static final String KEY_COMPLETED = "completed";
    
    private DatabaseHelper dbHelper;
    
    public DetoxChallengeModel(Context context) {
        super(context);
        dbHelper = new DatabaseHelper(context);
    }
    
    @Override
    public void initialize() {
        // No initialization needed
    }
    
    @Override
    public void cleanup() {
        // No cleanup needed
    }
    
    /**
     * Check if there's an active challenge
     */
    public boolean isChallengeActive() {
        // In a real implementation, this would check if we're within the challenge period
        // For now, we'll just check if a challenge has been started
        return getSharedPreferences().getBoolean(KEY_CHALLENGE_ACTIVE, false);
    }
    
    /**
     * Start a new challenge
     */
    public void startChallenge(int goalPercentage) {
        // Calculate baseline from last 14 days of usage
        int baselineMinutes = calculateBaseline();
        
        // Save challenge settings
        getSharedPreferences().edit()
                .putBoolean(KEY_CHALLENGE_ACTIVE, true)
                .putLong(KEY_CHALLENGE_START_DATE, getStartOfWeek())
                .putInt(KEY_BASELINE_MINUTES, baselineMinutes)
                .putInt(KEY_GOAL_PERCENTAGE, goalPercentage)
                .putBoolean(KEY_COMPLETED, false)
                .apply();
    }
    
    /**
     * Cancel the current challenge
     */
    public void cancelChallenge() {
        getSharedPreferences().edit()
                .putBoolean(KEY_CHALLENGE_ACTIVE, false)
                .apply();
    }
    
    /**
     * Get the challenge start date (Monday of current week)
     */
    public long getChallengeStartDate() {
        return getSharedPreferences().getLong(KEY_CHALLENGE_START_DATE, 0);
    }
    
    /**
     * Get the baseline usage in minutes
     */
    public int getBaselineMinutes() {
        return getSharedPreferences().getInt(KEY_BASELINE_MINUTES, 0);
    }
    
    /**
     * Get the goal reduction percentage
     */
    public int getGoalPercentage() {
        return getSharedPreferences().getInt(KEY_GOAL_PERCENTAGE, 20); // Default 20%
    }
    
    /**
     * Get the goal usage in minutes (baseline - reduction)
     */
    public int getGoalMinutes() {
        int baseline = getBaselineMinutes();
        int percentage = getGoalPercentage();
        return (int) (baseline * (100 - percentage) / 100.0);
    }
    
    /**
     * Get the current progress (0-7 days)
     */
    public int getCurrentDay() {
        long startDate = getChallengeStartDate();
        if (startDate == 0) return 0;
        
        long today = getStartOfWeek();
        long diff = today - startDate;
        int days = (int) (diff / (24 * 60 * 60 * 1000L));
        
        // Return day of week (0-6, where 0 is Monday)
        return Math.min(6, Math.max(0, days));
    }
    
    /**
     * Get the current week's usage in minutes
     */
    public int getCurrentWeekUsageMinutes() {
        // Sum up usage from Monday to today
        long startDate = getStartOfWeek();
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(startDate);
        
        int totalMinutes = 0;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        
        // Add usage for each day from Monday to today
        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);
        
        for (int i = 0; i < 7; i++) {
            if (cal.after(today)) break; // Don't count future days
            
            String date = sdf.format(cal.getTime());
            long seconds = dbHelper.getScreenTimeForDate(date);
            totalMinutes += (int) (seconds / 60);
            
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }
        
        return totalMinutes;
    }
    
    /**
     * Get the progress percentage for the current day
     */
    public int getDailyProgressPercentage() {
        int day = getCurrentDay();
        if (day < 0 || day > 6) return 0;
        
        // Get today's usage
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String today = sdf.format(new Date());
        long seconds = dbHelper.getScreenTimeForDate(today);
        int todayMinutes = (int) (seconds / 60);
        
        // Calculate daily goal (goal minutes / 7 days)
        int dailyGoal = getGoalMinutes() / 7;
        
        if (dailyGoal <= 0) return 100;
        return Math.min(100, (int) (todayMinutes * 100.0 / dailyGoal));
    }
    
    /**
     * Get the overall progress percentage for the week
     */
    public int getWeeklyProgressPercentage() {
        int goalMinutes = getGoalMinutes();
        if (goalMinutes <= 0) return 100;
        
        int currentMinutes = getCurrentWeekUsageMinutes();
        return Math.min(100, (int) (currentMinutes * 100.0 / goalMinutes));
    }
    
    /**
     * Check if the challenge has been completed
     */
    public boolean isChallengeCompleted() {
        return getSharedPreferences().getBoolean(KEY_COMPLETED, false);
    }
    
    /**
     * Mark the challenge as completed and award points
     */
    public void completeChallenge() {
        if (isChallengeCompleted()) return;
        
        getSharedPreferences().edit()
                .putBoolean(KEY_COMPLETED, true)
                .apply();
        
        // Award points (e.g., 100 points for completing the challenge)
        int points = 100;
        dbHelper.addPointsToWallet(points);
        dbHelper.addReward("Weekly Detox Challenge Completed", points);
    }
    
    /**
     * Calculate baseline usage from last 14 days
     */
    private int calculateBaseline() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -14); // Start 14 days ago
        
        long totalSeconds = 0;
        int dayCount = 0;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        
        for (int i = 0; i < 14; i++) {
            String date = sdf.format(cal.getTime());
            long seconds = dbHelper.getScreenTimeForDate(date);
            if (seconds > 0) {
                totalSeconds += seconds;
                dayCount++;
            }
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }
        
        // Return average daily usage in minutes
        if (dayCount > 0) {
            return (int) (totalSeconds / (dayCount * 60));
        }
        return 60; // Default to 1 hour if no data
    }
    
    /**
     * Get the start of the current week (Monday)
     */
    private long getStartOfWeek() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }
    
    private android.content.SharedPreferences getSharedPreferences() {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
}