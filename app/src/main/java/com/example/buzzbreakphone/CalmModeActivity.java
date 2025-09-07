package com.example.buzzbreakphone;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.buzzbreakphone.utils.SoundManager;

import com.example.buzzbreakphone.controllers.CalmModeController;
import com.example.buzzbreakphone.controllers.ThemeController;
import com.example.buzzbreakphone.models.CalmModeModel;

import java.util.Locale;

public class CalmModeActivity extends AppCompatActivity {
    
    private static final long MILLIS_IN_MINUTE = 60000;
    
    private CalmModeController controller;
    private ThemeController themeController;
    private CalmModeModel calmModeModel;
    
    private TextView timerText;
    private TextView messageText;
    private Button stopButton;
    private Button resumeButton;
    private CountDownTimer currentTimer;
    private long timeRemaining;
    private boolean isRunning = false;
    
    // Sound manager for ambient sound playback
    private SoundManager soundManager;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply dark theme before setting content view
        setTheme(R.style.CalmModeDarkTheme);
        
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_calm_mode);
        
        // Keep screen on during calm mode
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        
        // Initialize models and controllers
        calmModeModel = new CalmModeModel(this);
        
        // Initialize sound manager and prepare ambient sound
        soundManager = new SoundManager();
        soundManager.initialize(this, R.raw.calm_ambient);
        
        // Get sound settings from CalmModeModel
        boolean soundEnabled = calmModeModel.isSoundEnabled();
        int volume = calmModeModel.getSoundVolume();
        
        // Set volume based on settings
        soundManager.setVolume(volume);
        
        // Start sound playback if enabled
        if (soundEnabled) {
            soundManager.play();
        }
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        
        // Initialize MVC components
        themeController = new ThemeController(this);
        themeController.initialize();
        controller = new CalmModeController(this);
        controller.initialize();
        
        initViews();
        setupListeners();
        
        // Get duration from intent or use default
        int durationMinutes = getIntent().getIntExtra("duration", controller.getDurationMinutes());
        startCalmMode(durationMinutes);
    }
    
    private void initViews() {
        timerText = findViewById(R.id.text_timer);
        messageText = findViewById(R.id.text_message);
        stopButton = findViewById(R.id.button_stop);
        resumeButton = findViewById(R.id.button_resume);
    }
    
    private void setupListeners() {
        stopButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopCalmMode();
            }
        });
        
        resumeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isRunning) {
                    pauseTimer();
                    resumeButton.setText("Resume");
                } else {
                    resumeTimer();
                    resumeButton.setText("Pause");
                }
            }
        });
    }
    
    private void startCalmMode(int durationMinutes) {
        timeRemaining = durationMinutes * MILLIS_IN_MINUTE;
        updateTimerDisplay();
        
        String message = String.format(Locale.getDefault(), 
            "Take a deep breath and relax for %d minutes", durationMinutes);
        messageText.setText(message);
        
        startTimer();
    }
    
    private void startTimer() {
        if (currentTimer != null) {
            currentTimer.cancel();
        }
        
        isRunning = true;
        resumeButton.setText("Pause");
        
        currentTimer = new CountDownTimer(timeRemaining, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeRemaining = millisUntilFinished;
                updateTimerDisplay();
            }

            @Override
            public void onFinish() {
                isRunning = false;
                timeRemaining = 0;
                updateTimerDisplay();
                
                // Stop sound playback when timer finishes
                if (soundManager != null) {
                    soundManager.pause();
                }
                
                // Auto-close when timer completes
                finish();
            }
        };
        
        currentTimer.start();
    }
    
    private void pauseTimer() {
        if (currentTimer != null) {
            currentTimer.cancel();
        }
        isRunning = false;
    }
    
    private void resumeTimer() {
        startTimer();
    }
    
    private void stopCalmMode() {
        if (currentTimer != null) {
            currentTimer.cancel();
        }
        finish();
    }
    
    private void updateTimerDisplay() {
        int minutes = (int) (timeRemaining / MILLIS_IN_MINUTE);
        int seconds = (int) ((timeRemaining % MILLIS_IN_MINUTE) / 1000);
        String timeString = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
        timerText.setText(timeString);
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
        if (currentTimer != null) {
            currentTimer.cancel();
        }
        if (themeController != null) {
            themeController.cleanup();
        }
        if (controller != null) {
            controller.cleanup();
        }
        
        // Release sound resources
        if (soundManager != null) {
            soundManager.release();
        }
        
        // Remove keep screen on flag
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }
    
    @Override
    public void onBackPressed() {
        // Prevent back button from closing during calm mode
        // User must use the stop button
    }
}