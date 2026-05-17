package com.mhdarslan.stockscout.Activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.mhdarslan.stockscout.R;
import com.mhdarslan.stockscout.databinding.ActivityItemDetailBinding;

public class ItemDetailActivity extends AppCompatActivity {
    ActivityItemDetailBinding binding;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityItemDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        clickListeners();


    }

    private void clickListeners() {
        binding.btnBack.setOnClickListener(view -> {
            finish();
        });

        binding.btnPick.setOnClickListener(view -> {
            startActivity(new Intent(this, PickActivity.class));
            finish();
        });
    }
}