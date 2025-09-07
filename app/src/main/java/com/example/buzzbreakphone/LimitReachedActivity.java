package com.example.buzzbreakphone;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.buzzbreakphone.controllers.BuzzModeController;
import com.example.buzzbreakphone.controllers.ScreenTimeLimiterController;
import com.example.buzzbreakphone.controllers.ThemeController;

public class LimitReachedActivity extends AppCompatActivity {
    
    private ScreenTimeLimiterController controller;
    private ThemeController themeController;
    
    // UI element variables removed as they're no longer needed
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        
        // Initialize MVC components
        themeController = new ThemeController(this);
        themeController.initialize();
        controller = new ScreenTimeLimiterController(this);
        controller.initialize();
        
        // Automatically redirect to BuzzMode in locked state
        startBuzzModeInLockedState();
        
        // Note: We're not setting content view or initializing UI elements
        // since we're immediately redirecting to BuzzMode
    }
    
    // Methods removed: initViews, updateUI, and setupListeners are no longer needed
    // since we're automatically redirecting to BuzzMode in locked state
    
    // startCalmMode method removed as it's no longer needed
    
    /**
     * Automatically start BuzzMode in locked state
     */
    private void startBuzzModeInLockedState() {
        // Create intent for BuzzMode
        Intent intent = new Intent(this, BuzzModeActivity.class);
        
        // Set BuzzMode to locked state using the controller
        BuzzModeController buzzModeController = new BuzzModeController(this);
        buzzModeController.initialize();
        buzzModeController.setLocked(true); // Lock the BuzzMode
        
        // Start BuzzMode activity
        startActivity(intent);
        
        // Close this activity
        finish();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Reapply theme when returning to the activity
        themeController.getThemeManager().applyFullTheme(this);
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (themeController != null) {
            themeController.cleanup();
        }
        if (controller != null) {
            controller.cleanup();
        }
    }
}