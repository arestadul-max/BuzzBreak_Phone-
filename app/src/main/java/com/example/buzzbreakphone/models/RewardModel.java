package com.example.buzzbreakphone.models;

import android.content.Context;
import android.database.Cursor;
import android.util.Log;

import com.example.buzzbreakphone.DatabaseHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Model class for handling reward system functionality.
 * Manages points, wallet balance, and reward history.
 */
public class RewardModel extends BaseModel {
    private static final String TAG = "RewardModel";
    
    private DatabaseHelper dbHelper;
    
    public static class Reward {
        public long id;
        public String earnedOn;
        public String reason;
        public int points;
        public boolean redeemed;
        
        public Reward(long id, String earnedOn, String reason, int points, boolean redeemed) {
            this.id = id;
            this.earnedOn = earnedOn;
            this.reason = reason;
            this.points = points;
            this.redeemed = redeemed;
        }
    }
    
    public RewardModel(Context context) {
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
     * Get the current wallet balance
     */
    public int getWalletBalance() {
        return dbHelper.getWalletBalance();
    }
    
    /**
     * Add points to the wallet
     */
    public void addPoints(int points, String reason) {
        if (points > 0) {
            dbHelper.addPointsToWallet(points);
            dbHelper.addReward(reason, points);
        }
    }
    
    /**
     * Deduct points from the wallet
     */
    public boolean deductPoints(int points, String reason) {
        if (points > 0 && dbHelper.deductPointsFromWallet(points)) {
            dbHelper.addReward(reason, -points);
            return true;
        }
        return false;
    }
    
    /**
     * Get reward history
     */
    public List<Reward> getRewardHistory() {
        List<Reward> rewards = new ArrayList<>();
        
        // In a real implementation, we would query the database
        // For now, we'll return an empty list as the database helper already handles this
        return rewards;
    }
    
    /**
     * Calculate points for screen time reduction
     * 1 minute saved = 1 point, with daily cap
     */
    public int calculatePointsForReduction(long secondsSaved) {
        int minutesSaved = (int) (secondsSaved / 60);
        // Cap at 240 points per day (4 hours)
        return Math.min(240, minutesSaved);
    }
    
    /**
     * Award points for detox challenge completion
     */
    public void awardDetoxChallengePoints() {
        int points = 100; // Fixed points for completing challenge
        addPoints(points, "Weekly Detox Challenge Completed");
    }
    
    /**
     * Check if user is eligible for daily usage reduction reward
     */
    public boolean isEligibleForDailyReward() {
        // Check if user has reduced usage today
        // This would require comparing today's usage with baseline
        // For now, we'll just return true to demonstrate the concept
        return true;
    }
}