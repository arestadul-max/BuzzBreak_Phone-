package com.example.buzzbreakphone.utils;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.util.Log;

/**
 * Utility class to manage background sound playback for Calm Mode
 */
public class SoundManager {
    private static final String TAG = "SoundManager";
    
    private MediaPlayer mediaPlayer;
    private boolean isPlaying = false;
    private float volume = 0.5f; // Default volume (0.0 to 1.0)
    
    /**
     * Initialize the sound manager with a raw resource
     * 
     * @param context The application context
     * @param rawResourceId The raw resource ID of the sound file
     */
    public void initialize(Context context, int rawResourceId) {
        try {
            // Release any existing MediaPlayer
            release();
            
            // Create and configure the MediaPlayer
            mediaPlayer = MediaPlayer.create(context, rawResourceId);
            mediaPlayer.setLooping(true); // Loop the sound continuously
            
            // Configure audio attributes for ambient sound
            AudioAttributes audioAttributes = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build();
            mediaPlayer.setAudioAttributes(audioAttributes);
            
            // Set volume
            setVolume(volume);
            
            // Prepare for playback
            mediaPlayer.prepare();
        } catch (Exception e) {
            Log.e(TAG, "Error initializing MediaPlayer: " + e.getMessage());
        }
    }
    
    /**
     * Start playing the sound
     */
    public void play() {
        if (mediaPlayer != null && !isPlaying) {
            mediaPlayer.start();
            isPlaying = true;
        }
    }
    
    /**
     * Pause the sound playback
     */
    public void pause() {
        if (mediaPlayer != null && isPlaying) {
            mediaPlayer.pause();
            isPlaying = false;
        }
    }
    
    /**
     * Set the volume level
     * 
     * @param volumePercent Volume percentage (0-100)
     */
    public void setVolume(int volumePercent) {
        // Convert percentage (0-100) to MediaPlayer volume (0.0-1.0)
        this.volume = Math.max(0, Math.min(100, volumePercent)) / 100.0f;
        
        if (mediaPlayer != null) {
            mediaPlayer.setVolume(volume, volume);
        }
    }
    
    /**
     * Set the volume level directly (0.0-1.0)
     */
    public void setVolume(float volume) {
        this.volume = Math.max(0.0f, Math.min(1.0f, volume));
        
        if (mediaPlayer != null) {
            mediaPlayer.setVolume(this.volume, this.volume);
        }
    }
    
    /**
     * Check if sound is currently playing
     */
    public boolean isPlaying() {
        return isPlaying;
    }
    
    /**
     * Release resources when no longer needed
     */
    public void release() {
        if (mediaPlayer != null) {
            if (isPlaying) {
                mediaPlayer.stop();
            }
            mediaPlayer.release();
            mediaPlayer = null;
            isPlaying = false;
        }
    }
}