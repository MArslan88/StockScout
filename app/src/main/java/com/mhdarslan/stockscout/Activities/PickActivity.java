package com.mhdarslan.stockscout.Activities;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.mhdarslan.stockscout.R;
import com.mhdarslan.stockscout.databinding.ActivityPickBinding;

public class PickActivity extends AppCompatActivity {
    ActivityPickBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPickBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        clickListeners();
    }

    private void clickListeners() {
        binding.btnOk.setOnClickListener(view -> {
            finish();
        });
    }
}