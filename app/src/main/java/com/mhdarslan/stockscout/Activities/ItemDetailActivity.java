package com.mhdarslan.stockscout.Activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.mhdarslan.stockscout.Adapters.AliasesAdapter;
import com.mhdarslan.stockscout.Connectivity.HttpWeb;
import com.mhdarslan.stockscout.DBHelper.DatabaseHelper;
import com.mhdarslan.stockscout.Helper.UIHelper;
import com.mhdarslan.stockscout.Models.ConfirmationModel;
import com.mhdarslan.stockscout.Models.PickModel;
import com.mhdarslan.stockscout.Models.Products;
import com.mhdarslan.stockscout.R;
import com.mhdarslan.stockscout.Utills.DateFormater;
import com.mhdarslan.stockscout.databinding.ActivityItemDetailBinding;

import java.util.UUID;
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

                ConfirmationModel confirmationModel = new ConfirmationModel(
                        product.getName() + "(" + product.getItemCode() + ")",
                        product.getUpdatedAt(),
                        product.getOnHandQty(),
                        syncStatus);
                PickModel pickModel = new PickModel();
                pickModel.setId(UUID.randomUUID().toString());
                pickModel.setItemCode(product.getItemCode());
                pickModel.setNewQuantity(product.getOnHandQty());
                pickModel.setTimestamp(product.getUpdatedAt());
                pickModel.setSyncStatus(syncStatus);
                Executors.newSingleThreadExecutor().execute(() -> {
                    databaseHelper.daoHelper().updateProduct(product);
                    databaseHelper.daoHelper().insertPickProduct(pickModel);
                    runOnUiThread(() -> {
                        Intent intent = new Intent(this, PickActivity.class);
                        intent.putExtra("confirmationModel", confirmationModel);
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