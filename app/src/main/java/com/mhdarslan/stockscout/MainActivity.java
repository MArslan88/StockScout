package com.mhdarslan.stockscout;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.mhdarslan.stockscout.Activities.ItemDetailActivity;
import com.mhdarslan.stockscout.Adapters.ProductAdapter;
import com.mhdarslan.stockscout.DBHelper.DatabaseHelper;
import com.mhdarslan.stockscout.Models.Products;
import com.mhdarslan.stockscout.databinding.ActivityMainBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {
    ActivityMainBinding binding;
    ProductAdapter productAdapter;
    List<Products> productsList;
    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.rvProducts.setLayoutManager(new LinearLayoutManager(this));
        productsList = new ArrayList<>();

        databaseHelper = DatabaseHelper.getDb(this);
        clickListeners();
        getProducts();




    }

    private void getProducts() {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<Products> list = databaseHelper.daoHelper().getAllProducts();
            runOnUiThread(() -> {
                productsList.clear();
                productsList.addAll(list);
                if (!productsList.isEmpty()) {
                    productAdapter = new ProductAdapter(this, productsList, new ProductAdapter.OnItemClick() {
                        @Override
                        public void onClick(Products products) {

                            startActivity(new Intent(MainActivity.this, ItemDetailActivity.class).putExtra("product", products));
                        }
                    });
                    binding.rvProducts.setAdapter(productAdapter);
                }
            });
        });
    }

    private void clickListeners() {
        binding.btnBarcode.setOnClickListener(view -> {
            startActivity(new Intent(this, ItemDetailActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        
    }
}