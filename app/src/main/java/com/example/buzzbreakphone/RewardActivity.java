package com.example.buzzbreakphone;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.buzzbreakphone.controllers.RewardController;
import com.example.buzzbreakphone.controllers.ThemeController;
import com.example.buzzbreakphone.models.RewardModel;

import java.util.List;

public class RewardActivity extends AppCompatActivity {
    
    private RewardController controller;
    private ThemeController themeController;
    
    private TextView walletBalanceText;
    private RecyclerView rewardHistoryRecycler;
    private Button redeemButton;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_reward);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        
        // Initialize MVC components
        themeController = new ThemeController(this);
        themeController.initialize();
        controller = new RewardController(this);
        controller.initialize();
        
        initViews();
        updateUI();
        setupListeners();
    }
    
    private void initViews() {
        walletBalanceText = findViewById(R.id.text_wallet_balance);
        rewardHistoryRecycler = findViewById(R.id.recycler_reward_history);
        redeemButton = findViewById(R.id.button_redeem);
        
        rewardHistoryRecycler.setLayoutManager(new LinearLayoutManager(this));
    }
    
    private void updateUI() {
        // Update wallet balance
        int balance = controller.getWalletBalance();
        walletBalanceText.setText(String.format("%d points", balance));
        
        // Update reward history
        List<RewardModel.Reward> rewards = controller.getRewardHistory();
        // For now, we'll use a simple adapter
        // In a real implementation, we would create a proper adapter
    }
    
    private void setupListeners() {
        redeemButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Show redemption options
                showRedemptionOptions();
            }
        });
    }
    
    private void showRedemptionOptions() {
        // In a real implementation, this would show a dialog or new activity
        // with redemption options
        android.widget.Toast.makeText(this, "Redemption feature coming soon!", 
            android.widget.Toast.LENGTH_SHORT).show();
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