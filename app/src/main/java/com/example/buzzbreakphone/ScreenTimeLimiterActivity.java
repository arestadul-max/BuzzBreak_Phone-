package com.example.buzzbreakphone;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.buzzbreakphone.controllers.ScreenTimeLimiterController;
import com.example.buzzbreakphone.controllers.ThemeController;

import java.util.Locale;

public class ScreenTimeLimiterActivity extends AppCompatActivity {
    
    private ScreenTimeLimiterController controller;
    private ThemeController themeController;
    
    private CheckBox enableCheckBox;
    private SeekBar limitSeekBar;
    private TextView limitValueText;
    private CheckBox strictModeCheckBox;
    private SeekBar snoozeDurationSeekBar;
    private TextView snoozeDurationText;
    private SeekBar snoozeCooldownSeekBar;
    private TextView snoozeCooldownText;
    private Button saveButton;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_screen_time_limiter);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        
        // Initialize MVC components
        themeController = new ThemeController(this);
        themeController.initialize();
        controller = new ScreenTimeLimiterController(this);
        controller.initialize();
        
        initViews();
        loadSettings();
        setupListeners();
    }
    
    private void initViews() {
        enableCheckBox = findViewById(R.id.checkbox_enable);
        limitSeekBar = findViewById(R.id.seekbar_limit);
        limitValueText = findViewById(R.id.text_limit_value);
        strictModeCheckBox = findViewById(R.id.checkbox_strict_mode);
        snoozeDurationSeekBar = findViewById(R.id.seekbar_snooze_duration);
        snoozeDurationText = findViewById(R.id.text_snooze_duration_value);
        snoozeCooldownSeekBar = findViewById(R.id.seekbar_snooze_cooldown);
        snoozeCooldownText = findViewById(R.id.text_snooze_cooldown_value);
        saveButton = findViewById(R.id.button_save);
        
        // Configure seek bars
        limitSeekBar.setMax(240); // 4 hours max
        limitSeekBar.setProgress(60); // Default 1 hour
        
        snoozeDurationSeekBar.setMax(60); // 60 minutes max
        snoozeDurationSeekBar.setProgress(5); // Default 5 minutes
        
        snoozeCooldownSeekBar.setMax(48); // 48 hours max
        snoozeCooldownSeekBar.setProgress(24); // Default 24 hours
    }
    
    private void loadSettings() {
        enableCheckBox.setChecked(controller.isEnabled());
        
        int limitMinutes = controller.getLimitMinutes();
        limitSeekBar.setProgress(limitMinutes);
        updateLimitText(limitMinutes);
        
        strictModeCheckBox.setChecked(controller.isStrictMode());
        
        int snoozeDuration = controller.getSnoozeDuration();
        snoozeDurationSeekBar.setProgress(snoozeDuration);
        updateSnoozeDurationText(snoozeDuration);
        
        int snoozeCooldown = controller.getSnoozeCooldown();
        snoozeCooldownSeekBar.setProgress(snoozeCooldown);
        updateSnoozeCooldownText(snoozeCooldown);
        
        // Update UI state to set correct button text
        updateUIState();
    }
    
    private void setupListeners() {
        enableCheckBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                updateUIState();
            }
        });
        
        limitSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                // Ensure minimum of 1 minute
                if (progress < 1) {
                    seekBar.setProgress(1);
                    progress = 1;
                }
                updateLimitText(progress);
            }
            
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        
        snoozeDurationSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                // Ensure minimum of 1 minute
                if (progress < 1) {
                    seekBar.setProgress(1);
                    progress = 1;
                }
                updateSnoozeDurationText(progress);
            }
            
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        
        snoozeCooldownSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                // Ensure minimum of 1 hour
                if (progress < 1) {
                    seekBar.setProgress(1);
                    progress = 1;
                }
                updateSnoozeCooldownText(progress);
            }
            
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        
        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveSettings();
            }
        });
    }
    
    private void updateUIState() {
        boolean enabled = enableCheckBox.isChecked();
        limitSeekBar.setEnabled(true); // Always enable limit setting
        strictModeCheckBox.setEnabled(true); // Always enable strict mode setting
        snoozeDurationSeekBar.setEnabled(true); // Always enable snooze settings
        snoozeCooldownSeekBar.setEnabled(true); // Always enable snooze settings
        
        // Update button text based on whether the limiter is enabled
        if (enabled) {
            saveButton.setText("Update Screen Limiter");
        } else {
            saveButton.setText("Enable Screen Limiter");
        }
    }
    
    private void updateLimitText(int minutes) {
        String text;
        if (minutes < 60) {
            text = String.format(Locale.getDefault(), "%d min", minutes);
        } else {
            int hours = minutes / 60;
            int remainingMinutes = minutes % 60;
            if (remainingMinutes == 0) {
                text = String.format(Locale.getDefault(), "%d hr", hours);
            } else {
                text = String.format(Locale.getDefault(), "%d hr %d min", hours, remainingMinutes);
            }
        }
        limitValueText.setText(text);
    }
    
    private void updateSnoozeDurationText(int minutes) {
        String text = String.format(Locale.getDefault(), "%d min", minutes);
        snoozeDurationText.setText(text);
    }
    
    private void updateSnoozeCooldownText(int hours) {
        String text;
        if (hours < 24) {
            text = String.format(Locale.getDefault(), "%d hr", hours);
        } else {
            int days = hours / 24;
            int remainingHours = hours % 24;
            if (remainingHours == 0) {
                text = String.format(Locale.getDefault(), "%d day%s", days, days > 1 ? "s" : "");
            } else {
                text = String.format(Locale.getDefault(), "%d day%s %d hr", days, days > 1 ? "s" : "", remainingHours);
            }
        }
        snoozeCooldownText.setText(text);
    }
    
    private void saveSettings() {
        // Always enable the screen limiter when the button is clicked
        controller.setEnabled(true);
        enableCheckBox.setChecked(true);
        
        int limitMinutes = limitSeekBar.getProgress();
        controller.setLimitMinutes(limitMinutes);
        
        controller.setStrictMode(strictModeCheckBox.isChecked());
        
        int snoozeDuration = snoozeDurationSeekBar.getProgress();
        controller.setSnoozeDuration(snoozeDuration);
        
        int snoozeCooldown = snoozeCooldownSeekBar.getProgress();
        controller.setSnoozeCooldown(snoozeCooldown);
        
        Toast.makeText(this, "Screen Limiter Enabled", Toast.LENGTH_SHORT).show();
        
        // Start the countdown immediately with the set limit
        if (limitMinutes > 0) {
            controller.startCountdown(limitMinutes);
        } else {
            Toast.makeText(this, "Please set a daily limit greater than 0", Toast.LENGTH_SHORT).show();
            return; // Don't finish the activity if no limit is set
        }
        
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