package com.example.buzzbreakphone;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.buzzbreakphone.controllers.DetoxChallengeController;
import com.example.buzzbreakphone.controllers.ThemeController;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class DetoxChallengeActivity extends AppCompatActivity {
    
    private DetoxChallengeController controller;
    private ThemeController themeController;
    
    private TextView titleText;
    private TextView baselineText;
    private TextView goalText;
    private TextView currentUsageText;
    private ProgressBar weeklyProgress;
    private TextView weeklyProgressText;
    private TextView[] dayProgressTexts = new TextView[7];
    private Button joinButton;
    private Button shareButton;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detox_challenge);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        
        // Initialize MVC components
        themeController = new ThemeController(this);
        themeController.initialize();
        controller = new DetoxChallengeController(this);
        controller.initialize();
        
        initViews();
        updateUI();
        setupListeners();
    }
    
    private void initViews() {
        titleText = findViewById(R.id.text_title);
        baselineText = findViewById(R.id.text_baseline);
        goalText = findViewById(R.id.text_goal);
        currentUsageText = findViewById(R.id.text_current_usage);
        weeklyProgress = findViewById(R.id.progress_weekly);
        weeklyProgressText = findViewById(R.id.text_weekly_progress);
        
        // Day progress texts
        dayProgressTexts[0] = findViewById(R.id.text_monday_progress);
        dayProgressTexts[1] = findViewById(R.id.text_tuesday_progress);
        dayProgressTexts[2] = findViewById(R.id.text_wednesday_progress);
        dayProgressTexts[3] = findViewById(R.id.text_thursday_progress);
        dayProgressTexts[4] = findViewById(R.id.text_friday_progress);
        dayProgressTexts[5] = findViewById(R.id.text_saturday_progress);
        dayProgressTexts[6] = findViewById(R.id.text_sunday_progress);
        
        joinButton = findViewById(R.id.button_join);
        shareButton = findViewById(R.id.button_share);
    }
    
    private void updateUI() {
        if (controller.isChallengeActive()) {
            // Show active challenge UI
            titleText.setText("Weekly Detox Challenge");
            joinButton.setText("Cancel Challenge");
            joinButton.setVisibility(View.VISIBLE);
            shareButton.setVisibility(View.VISIBLE);
            
            // Show challenge details
            int baselineMinutes = controller.getBaselineMinutes();
            int goalPercentage = controller.getGoalPercentage();
            int goalMinutes = controller.getGoalMinutes();
            
            baselineText.setText(String.format(Locale.getDefault(), 
                "Your baseline: %d min/day", baselineMinutes));
            goalText.setText(String.format(Locale.getDefault(), 
                "Goal: Reduce by %d%% (%d min/day)", goalPercentage, goalMinutes));
            
            // Update current usage
            int currentWeekMinutes = controller.getCurrentWeekUsageMinutes();
            currentUsageText.setText(String.format(Locale.getDefault(), 
                "This week: %d min", currentWeekMinutes));
            
            // Update weekly progress
            int weeklyProgressPercent = controller.getWeeklyProgressPercentage();
            weeklyProgress.setProgress(weeklyProgressPercent);
            weeklyProgressText.setText(String.format(Locale.getDefault(), 
                "%d%%", weeklyProgressPercent));
            
            // Update daily progress
            int dailyProgressPercent = controller.getDailyProgressPercentage();
            for (int i = 0; i < 7; i++) {
                if (i <= controller.getCurrentDay()) {
                    // Past or current day
                    if (i == controller.getCurrentDay()) {
                        // Current day
                        dayProgressTexts[i].setText(String.format(Locale.getDefault(), 
                            "%d%%", dailyProgressPercent));
                        dayProgressTexts[i].setBackgroundResource(R.drawable.progress_current_day);
                    } else {
                        // Past day
                        dayProgressTexts[i].setText("100%");
                        dayProgressTexts[i].setBackgroundResource(R.drawable.progress_completed_day);
                    }
                } else {
                    // Future day
                    dayProgressTexts[i].setText("");
                    dayProgressTexts[i].setBackgroundResource(R.drawable.progress_future_day);
                }
            }
            
            // Check if challenge is completed
            if (controller.isChallengeCompleted()) {
                joinButton.setText("Challenge Completed!");
                joinButton.setEnabled(false);
            }
        } else {
            // Show join challenge UI
            titleText.setText("Weekly Detox Challenge");
            joinButton.setText("Join Challenge");
            joinButton.setVisibility(View.VISIBLE);
            shareButton.setVisibility(View.GONE);
            
            // Show default information
            baselineText.setText("Join to calculate your baseline usage");
            goalText.setText("Set a goal to reduce your weekly screen time");
            currentUsageText.setText("Your weekly usage will appear here");
            weeklyProgress.setProgress(0);
            weeklyProgressText.setText("0%");
            
            // Reset daily progress
            for (int i = 0; i < 7; i++) {
                dayProgressTexts[i].setText("");
                dayProgressTexts[i].setBackgroundResource(R.drawable.progress_future_day);
            }
        }
    }
    
    private void setupListeners() {
        joinButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (controller.isChallengeActive()) {
                    // Cancel challenge
                    controller.cancelChallenge();
                    updateUI();
                } else {
                    // Join challenge with default 20% reduction goal
                    controller.startChallenge(20);
                    updateUI();
                }
            }
        });
        
        shareButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Share challenge progress
                shareChallengeProgress();
            }
        });
    }
    
    private void shareChallengeProgress() {
        StringBuilder shareText = new StringBuilder();
        shareText.append("📱 BuzzBreak Weekly Detox Challenge\n");
        
        if (controller.isChallengeActive()) {
            int baselineMinutes = controller.getBaselineMinutes();
            int goalPercentage = controller.getGoalPercentage();
            int goalMinutes = controller.getGoalMinutes();
            int weeklyProgressPercent = controller.getWeeklyProgressPercentage();
            
            shareText.append(String.format(Locale.getDefault(), 
                "Baseline: %d min/day\n", baselineMinutes));
            shareText.append(String.format(Locale.getDefault(), 
                "Goal: Reduce by %d%% (%d min/day)\n", goalPercentage, goalMinutes));
            shareText.append(String.format(Locale.getDefault(), 
                "Weekly Progress: %d%%\n", weeklyProgressPercent));
            shareText.append("#DigitalWellness #ScreenTimeChallenge");
        } else {
            shareText.append("Join me in reducing screen time with BuzzBreak!");
        }
        
        android.content.Intent shareIntent = new android.content.Intent(android.content.Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(android.content.Intent.EXTRA_TEXT, shareText.toString());
        
        startActivity(android.content.Intent.createChooser(shareIntent, "Share Challenge"));
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Reapply theme when returning to the activity
        themeController.getThemeManager().applyFullTheme(this);
        
        // Update UI with latest data
        updateUI();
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