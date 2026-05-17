package com.mhdarslan.stockscout;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.mhdarslan.stockscout.Activities.ItemDetailActivity;
import com.mhdarslan.stockscout.Activities.SplashActivity;
import com.mhdarslan.stockscout.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {
    ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBarcode.setOnClickListener(view -> {
            startActivity(new Intent(this, ItemDetailActivity.class));
        });



    }
}