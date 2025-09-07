package com.example.buzzbreakphone.models;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Model class for handling calm mode functionality.
 * Manages calm mode settings and preferences.
 */
public class CalmModeModel extends BaseModel {
    private static final String PREFS_NAME = "calm_mode_prefs";
    private static final String KEY_ENABLED = "enabled";
    private static final String KEY_DURATION = "duration";
    private static final String KEY_SOUND_ENABLED = "sound_enabled";
    private static final String KEY_SOUND_VOLUME = "sound_volume";
    
    private SharedPreferences prefs;
    
    public CalmModeModel(Context context) {
        super(context);
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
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
     * Check if calm mode is enabled
     */
    public boolean isEnabled() {
        return prefs.getBoolean(KEY_ENABLED, false);
    }
    
    /**
     * Enable or disable calm mode
     */
    public void setEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply();
    }
    
    /**
     * Get the calm mode duration in minutes
     */
    public int getDurationMinutes() {
        return prefs.getInt(KEY_DURATION, 5); // Default 5 minutes
    }
    
    /**
     * Set the calm mode duration in minutes
     */
    public void setDurationMinutes(int minutes) {
        prefs.edit().putInt(KEY_DURATION, minutes).apply();
    }
    
    /**
     * Check if sound is enabled for calm mode
     */
    public boolean isSoundEnabled() {
        return prefs.getBoolean(KEY_SOUND_ENABLED, false);
    }
    
    /**
     * Enable or disable sound for calm mode
     */
    public void setSoundEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_SOUND_ENABLED, enabled).apply();
    }
    
    /**
     * Get the sound volume level (0-100)
     */
    public int getSoundVolume() {
        return prefs.getInt(KEY_SOUND_VOLUME, 50); // Default 50%
    }
    
    /**
     * Set the sound volume level (0-100)
     */
    public void setSoundVolume(int volume) {
        // Clamp volume between 0 and 100
        volume = Math.max(0, Math.min(100, volume));
        prefs.edit().putInt(KEY_SOUND_VOLUME, volume).apply();
    }
}