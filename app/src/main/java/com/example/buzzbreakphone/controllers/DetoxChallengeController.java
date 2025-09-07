package com.example.buzzbreakphone.controllers;

import android.content.Context;

import com.example.buzzbreakphone.models.DetoxChallengeModel;

/**
 * Controller class for handling detox challenge functionality.
 * Coordinates between the view and the model for detox challenge features.
 */
public class DetoxChallengeController {
    private DetoxChallengeModel model;
    private Context context;
    
    public DetoxChallengeController(Context context) {
        this.context = context;
        this.model = new DetoxChallengeModel(context);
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
     * Check if there's an active challenge
     */
    public boolean isChallengeActive() {
        return model.isChallengeActive();
    }
    
    /**
     * Start a new challenge
     */
    public void startChallenge(int goalPercentage) {
        model.startChallenge(goalPercentage);
    }
    
    /**
     * Cancel the current challenge
     */
    public void cancelChallenge() {
        model.cancelChallenge();
    }
    
    /**
     * Get the challenge start date
     */
    public long getChallengeStartDate() {
        return model.getChallengeStartDate();
    }
    
    /**
     * Get the baseline usage in minutes
     */
    public int getBaselineMinutes() {
        return model.getBaselineMinutes();
    }
    
    /**
     * Get the goal reduction percentage
     */
    public int getGoalPercentage() {
        return model.getGoalPercentage();
    }
    
    /**
     * Get the goal usage in minutes
     */
    public int getGoalMinutes() {
        return model.getGoalMinutes();
    }
    
    /**
     * Get the current day of the challenge (0-6)
     */
    public int getCurrentDay() {
        return model.getCurrentDay();
    }
    
    /**
     * Get the current week's usage in minutes
     */
    public int getCurrentWeekUsageMinutes() {
        return model.getCurrentWeekUsageMinutes();
    }
    
    /**
     * Get the daily progress percentage
     */
    public int getDailyProgressPercentage() {
        return model.getDailyProgressPercentage();
    }
    
    /**
     * Get the weekly progress percentage
     */
    public int getWeeklyProgressPercentage() {
        return model.getWeeklyProgressPercentage();
    }
    
    /**
     * Check if the challenge has been completed
     */
    public boolean isChallengeCompleted() {
        return model.isChallengeCompleted();
    }
    
    /**
     * Mark the challenge as completed and award points
     */
    public void completeChallenge() {
        model.completeChallenge();
    }
}