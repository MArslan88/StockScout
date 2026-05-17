package com.mhdarslan.stockscout.Activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.mhdarslan.stockscout.Adapters.AliasesAdapter;
import com.mhdarslan.stockscout.Models.Products;
import com.mhdarslan.stockscout.R;
import com.mhdarslan.stockscout.Utills.DateFormater;
import com.mhdarslan.stockscout.databinding.ActivityItemDetailBinding;

public class ItemDetailActivity extends AppCompatActivity {
    ActivityItemDetailBinding binding;
    Products product;
    AliasesAdapter aliasesAdapter;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityItemDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.rvAliases.setLayoutManager(new LinearLayoutManager(this));
        product = getIntent().getParcelableExtra("product");
        getData();
        clickListeners();


    }

    private void getData() {
        if(product != null){
            binding.itemNameTxt.setText(product.getName());
            binding.itemCodeTxt.setText(product.getItemCode());
            binding.itemUomTxt.setText(product.getUom());
            binding.qtyTxt.setText(String.valueOf(product.getOnHandQty()));
            binding.updateDateTxt.setText(DateFormater.formatUtcDate(product.getUpdatedAt()));

            if(!product.getAliases().isEmpty()){
                aliasesAdapter = new AliasesAdapter(product.getAliases());
                binding.rvAliases.setAdapter(aliasesAdapter);
            }
        }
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