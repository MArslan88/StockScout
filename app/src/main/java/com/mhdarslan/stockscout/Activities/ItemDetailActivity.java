package com.mhdarslan.stockscout.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.mhdarslan.stockscout.Adapters.AliasesAdapter;
import com.mhdarslan.stockscout.Connectivity.HttpWeb;
import com.mhdarslan.stockscout.DBHelper.DatabaseHelper;
import com.mhdarslan.stockscout.Helper.UIHelper;
import com.mhdarslan.stockscout.Models.PickUiModel;
import com.mhdarslan.stockscout.Models.Products;
import com.mhdarslan.stockscout.R;
import com.mhdarslan.stockscout.Utills.DateFormater;
import com.mhdarslan.stockscout.databinding.ActivityItemDetailBinding;

import java.util.concurrent.Executors;

public class ItemDetailActivity extends AppCompatActivity {
    ActivityItemDetailBinding binding;
    Products product;
    AliasesAdapter aliasesAdapter;
    boolean syncStatus = false;
    DatabaseHelper databaseHelper;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityItemDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.rvAliases.setLayoutManager(new LinearLayoutManager(this));
        product = getIntent().getParcelableExtra("product");
        databaseHelper = DatabaseHelper.getDb(this);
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
            if(product.getOnHandQty() >= 1){
                if (HttpWeb.isConnectingToInternet(this)) {
                    syncStatus = true;
                }
                product.setOnHandQty(product.getOnHandQty() - 1);
                product.setUpdatedAt(DateFormater.getDate());

                PickUiModel pickUiModel = new PickUiModel(
                        product.getName() + "(" + product.getItemCode() + ")",
                        product.getUpdatedAt(),
                        product.getOnHandQty(),
                        syncStatus);
                Executors.newSingleThreadExecutor().execute(() -> {
                    databaseHelper.daoHelper().updateProduct(product);
                    runOnUiThread(() -> {
                        Intent intent = new Intent(this, PickActivity.class);
                        intent.putExtra("pickUiModel", pickUiModel);
                        startActivity(intent);
                        finish();
                    });
                });                
            } else {
                UIHelper.showErrorDialog(this, getString(R.string.warning), getString(R.string.insufficient_quantity),3);
            }
        });
    }
}