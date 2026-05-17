package com.mhdarslan.stockscout;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.mhdarslan.stockscout.Activities.ItemDetailActivity;
import com.mhdarslan.stockscout.Activities.SplashActivity;
import com.mhdarslan.stockscout.Adapters.ProductAdapter;
import com.mhdarslan.stockscout.DBHelper.DatabaseHelper;
import com.mhdarslan.stockscout.Models.Products;
import com.mhdarslan.stockscout.Services.RetrofitClient;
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

    private void getOnlineProducts() {
        RetrofitClient.getApiService().getProducts().enqueue(new retrofit2.Callback<List<Products>>() {
            @Override
            public void onResponse(retrofit2.Call<List<Products>> call,
                                   retrofit2.Response<List<Products>> response) {

                if (response.isSuccessful() && response.body() != null) {
                    List<Products> productsList = response.body();
                    if(!productsList.isEmpty()){
                        Executors.newSingleThreadExecutor().execute(() -> {
                            databaseHelper.daoHelper().insertAllProducts(productsList);
                        });
                    }

                } else {
                    System.out.println("Response error: " + response.message());
                    Toast.makeText(MainActivity.this, response.message(), Toast.LENGTH_SHORT).show();
                }
                getProducts();
            }

            @Override
            public void onFailure(retrofit2.Call<List<Products>> call, Throwable t) {
                t.printStackTrace();
                Toast.makeText(MainActivity.this, "Something went wrong", Toast.LENGTH_SHORT).show();
                getProducts();
            }
        });
    }

    private void clickListeners() {
        binding.btnBarcode.setOnClickListener(view -> {

        });

        binding.btnSynced.setOnClickListener(view -> {
            getOnlineProducts();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        getProducts();
    }
}