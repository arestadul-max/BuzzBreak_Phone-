package com.example.buzzbreakphone.controllers;

import android.content.Context;

import com.example.buzzbreakphone.models.CalmModeModel;

/**
 * Controller class for handling calm mode functionality.
 * Coordinates between the view and the model for calm mode features.
 */
public class CalmModeController {
    private CalmModeModel model;
    private Context context;
    
    public CalmModeController(Context context) {
        this.context = context;
        this.model = new CalmModeModel(context);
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
     * Check if calm mode is enabled
     */
    public boolean isEnabled() {
        return model.isEnabled();
    }
    
    /**
     * Enable or disable calm mode
     */
    public void setEnabled(boolean enabled) {
        model.setEnabled(enabled);
    }
    
    /**
     * Get the calm mode duration in minutes
     */
    public int getDurationMinutes() {
        return model.getDurationMinutes();
    }
    
    /**
     * Set the calm mode duration in minutes
     */
    public void setDurationMinutes(int minutes) {
        model.setDurationMinutes(minutes);
    }
    
    /**
     * Check if sound is enabled for calm mode
     */
    public boolean isSoundEnabled() {
        return model.isSoundEnabled();
    }
    
    /**
     * Enable or disable sound for calm mode
     */
    public void setSoundEnabled(boolean enabled) {
        model.setSoundEnabled(enabled);
    }
    
    /**
     * Get the sound volume level (0-100)
     */
    public int getSoundVolume() {
        return model.getSoundVolume();
    }
    
    /**
     * Set the sound volume level (0-100)
     */
    public void setSoundVolume(int volume) {
        model.setSoundVolume(volume);
    }
}