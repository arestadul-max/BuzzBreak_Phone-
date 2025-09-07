package com.example.buzzbreakphone.controllers;

import android.content.Context;

import com.example.buzzbreakphone.models.RewardModel;

import java.util.List;

/**
 * Controller class for handling reward system functionality.
 * Coordinates between the view and the model for reward features.
 */
public class RewardController {
    private RewardModel model;
    private Context context;
    
    public RewardController(Context context) {
        this.context = context;
        this.model = new RewardModel(context);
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
        model.cleanup();
    }
    
    /**
     * Get the current wallet balance
     */
    public int getWalletBalance() {
        return model.getWalletBalance();
    }
    
    /**
     * Add points to the wallet
     */
    public void addPoints(int points, String reason) {
        model.addPoints(points, reason);
    }
    
    /**
     * Deduct points from the wallet
     */
    public boolean deductPoints(int points, String reason) {
        return model.deductPoints(points, reason);
    }
    
    /**
     * Get reward history
     */
    public List<RewardModel.Reward> getRewardHistory() {
        return model.getRewardHistory();
    }
    
    /**
     * Calculate points for screen time reduction
     */
    public int calculatePointsForReduction(long secondsSaved) {
        return model.calculatePointsForReduction(secondsSaved);
    }
    
    /**
     * Award points for detox challenge completion
     */
    public void awardDetoxChallengePoints() {
        model.awardDetoxChallengePoints();
    }
    
    /**
     * Check if user is eligible for daily usage reduction reward
     */
    public boolean isEligibleForDailyReward() {
        return model.isEligibleForDailyReward();
    }
}