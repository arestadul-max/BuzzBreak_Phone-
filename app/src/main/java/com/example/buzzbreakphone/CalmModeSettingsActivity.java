package com.example.buzzbreakphone;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.buzzbreakphone.controllers.CalmModeController;
import com.example.buzzbreakphone.controllers.ThemeController;

import java.util.Locale;

public class CalmModeSettingsActivity extends AppCompatActivity {
    
    private CalmModeController controller;
    private ThemeController themeController;
    
    private CheckBox enableCheckBox;
    private SeekBar durationSeekBar;
    private TextView durationValueText;
    private CheckBox soundCheckBox;
    private SeekBar volumeSeekBar;
    private TextView volumeValueText;
    private Button saveButton;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_calm_mode_settings);
        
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
        loadSettings();
        setupListeners();
    }
    
    private void initViews() {
        enableCheckBox = findViewById(R.id.checkbox_enable);
        durationSeekBar = findViewById(R.id.seekbar_duration);
        durationValueText = findViewById(R.id.text_duration_value);
        soundCheckBox = findViewById(R.id.checkbox_sound);
        volumeSeekBar = findViewById(R.id.seekbar_volume);
        volumeValueText = findViewById(R.id.text_volume_value);
        saveButton = findViewById(R.id.button_save);
        
        // Configure seek bars
        durationSeekBar.setMax(10); // 10 positions (2, 5, 10 minutes)
        volumeSeekBar.setMax(100); // 0-100 volume
    }
    
    private void loadSettings() {
        enableCheckBox.setChecked(controller.isEnabled());
        
        int durationMinutes = controller.getDurationMinutes();
        // Map minutes to seekbar position
        int seekbarPosition = 0;
        if (durationMinutes <= 2) {
            seekbarPosition = 0;
        } else if (durationMinutes <= 5) {
            seekbarPosition = 1;
        } else {
            seekbarPosition = 2;
        }
        durationSeekBar.setProgress(seekbarPosition);
        updateDurationText(durationMinutes);
        
        soundCheckBox.setChecked(controller.isSoundEnabled());
        
        int volume = controller.getSoundVolume();
        volumeSeekBar.setProgress(volume);
        updateVolumeText(volume);
        
        updateUIState();
    }
    
    private void setupListeners() {
        enableCheckBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                updateUIState();
            }
        });
        
        durationSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                // Map seekbar position to minutes
                int minutes = 5; // Default
                if (progress == 0) {
                    minutes = 2;
                } else if (progress == 1) {
                    minutes = 5;
                } else {
                    minutes = 10;
                }
                updateDurationText(minutes);
            }
            
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        
        soundCheckBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                volumeSeekBar.setEnabled(isChecked);
                volumeValueText.setEnabled(isChecked);
            }
        });
        
        volumeSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                updateVolumeText(progress);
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
        durationSeekBar.setEnabled(enabled);
        durationValueText.setEnabled(enabled);
        soundCheckBox.setEnabled(enabled);
        boolean soundEnabled = soundCheckBox.isChecked() && enabled;
        volumeSeekBar.setEnabled(soundEnabled);
        volumeValueText.setEnabled(soundEnabled);
    }
    
    private void updateDurationText(int minutes) {
        String text = String.format(Locale.getDefault(), "%d min", minutes);
        durationValueText.setText(text);
    }
    
    private void updateVolumeText(int volume) {
        String text = String.format(Locale.getDefault(), "%d%%", volume);
        volumeValueText.setText(text);
    }
    
    private void saveSettings() {
        controller.setEnabled(enableCheckBox.isChecked());
        
        // Map seekbar position to minutes
        int durationPosition = durationSeekBar.getProgress();
        int durationMinutes = 5; // Default
        if (durationPosition == 0) {
            durationMinutes = 2;
        } else if (durationPosition == 1) {
            durationMinutes = 5;
        } else {
            durationMinutes = 10;
        }
        controller.setDurationMinutes(durationMinutes);
        
        controller.setSoundEnabled(soundCheckBox.isChecked());
        controller.setSoundVolume(volumeSeekBar.getProgress());
        
        android.widget.Toast.makeText(this, "Settings saved successfully", 
            android.widget.Toast.LENGTH_SHORT).show();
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