package com.mhdarslan.stockscout;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.ExistingWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;
import com.mhdarslan.stockscout.Activities.ItemDetailActivity;
import com.mhdarslan.stockscout.Activities.SplashActivity;
import com.mhdarslan.stockscout.Adapters.ProductAdapter;
import com.mhdarslan.stockscout.BarcodeReader.CaptureAct;
import com.mhdarslan.stockscout.Connectivity.HttpWeb;
import com.mhdarslan.stockscout.DBHelper.DatabaseHelper;
import com.mhdarslan.stockscout.Helper.UIHelper;
import com.mhdarslan.stockscout.Models.Products;
import com.mhdarslan.stockscout.Services.RetrofitClient;
import com.mhdarslan.stockscout.WorkManager.SyncWorker;
import com.mhdarslan.stockscout.databinding.ActivityMainBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Executors;

import cn.pedant.SweetAlert.SweetAlertDialog;

public class MainActivity extends AppCompatActivity {
    ActivityMainBinding binding;
    ProductAdapter productAdapter;
    List<Products> productsList;
    DatabaseHelper databaseHelper;
    SweetAlertDialog pDialog;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.rvProducts.setLayoutManager(new LinearLayoutManager(this));
        productsList = new ArrayList<>();

        databaseHelper = DatabaseHelper.getDb(this);
        dialogInit();
        clickListeners();
        setupSearch();
        setupSyncWorker();
    }

    private void setupSyncWorker() {
        Constraints constraints = new Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build();
        PeriodicWorkRequest syncRequest = new PeriodicWorkRequest.Builder(SyncWorker.class, 15, TimeUnit.MINUTES).setConstraints(constraints).build();
        WorkManager.getInstance(this).enqueueUniquePeriodicWork("SyncWork", ExistingPeriodicWorkPolicy.KEEP, syncRequest);

        // Also schedule a OneTimeWorkRequest that runs as soon as internet is available
        OneTimeWorkRequest immediateSyncRequest = new OneTimeWorkRequest.Builder(SyncWorker.class).setConstraints(constraints).build();
        WorkManager.getInstance(this).enqueueUniqueWork("ImmediateSync", ExistingWorkPolicy.KEEP, immediateSyncRequest
        );
    }

    private void dialogInit() {
        pDialog = new SweetAlertDialog(this, SweetAlertDialog.PROGRESS_TYPE);
        pDialog.getProgressHelper().setBarColor(Color.parseColor("#A5DC86"));
        pDialog.setTitleText("Loading");
        pDialog.setCancelable(false);
    }

    private void setupSearch() {
        binding.editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                filter(s.toString());
            }
        });
    }

    private void filter(String text) {
        Log.d("SearchDebug", "Filter text: " + text);
        if (productAdapter == null) {
            Log.d("SearchDebug", "productAdapter is null");
            binding.noItemTxt.setVisibility(View.VISIBLE);
            binding.rvProducts.setVisibility(View.GONE);
            return;
        }

        List<Products> filteredList = new ArrayList<>();
        for (Products item : productsList) {
            boolean matchesAlias = false;
            if (item.getAliases() != null) {
                for (String alias : item.getAliases()) {
                    if (alias.toLowerCase().contains(text.toLowerCase())) {
                        matchesAlias = true;
                        break;
                    }
                }
            }

            if (item.getItemCode().toLowerCase().contains(text.toLowerCase()) || matchesAlias) {
                filteredList.add(item);
            }
        }
        productAdapter.filterList(filteredList);

        if (filteredList.isEmpty()) {
            binding.noItemTxt.setVisibility(View.VISIBLE);
            binding.rvProducts.setVisibility(View.GONE);
        } else {
            binding.noItemTxt.setVisibility(View.GONE);
            binding.rvProducts.setVisibility(View.VISIBLE);
        }
    }

    private void getProducts() {
        if (binding.editText.getText().toString().isEmpty()) {
            Executors.newSingleThreadExecutor().execute(() -> {
                List<Products> list = databaseHelper.daoHelper().getAllProducts();
                runOnUiThread(() -> {
                    productsList.clear();
                    productsList.addAll(list);
                    if (!productsList.isEmpty()) {
                        binding.noItemTxt.setVisibility(View.GONE);
                        binding.rvProducts.setVisibility(View.VISIBLE);
                        productAdapter = new ProductAdapter(this, productsList, new ProductAdapter.OnItemClick() {
                            @Override
                            public void onClick(Products products) {
                                binding.editText.setText("");
                                binding.editText.clearFocus();
                                startActivity(new Intent(MainActivity.this, ItemDetailActivity.class).putExtra("product", products));
                            }
                        });
                        binding.rvProducts.setAdapter(productAdapter);
                    } else {
                        binding.noItemTxt.setVisibility(View.VISIBLE);
                        binding.rvProducts.setVisibility(View.GONE);
                    }
                });
            });
        }
    }

    private void getOnlineProducts() {
        pDialog.show();
        RetrofitClient.getApiService().getProducts().enqueue(new retrofit2.Callback<List<Products>>() {
            @Override
            public void onResponse(retrofit2.Call<List<Products>> call,
                                   retrofit2.Response<List<Products>> response) {

                if (response.isSuccessful() && response.body() != null) {
                    List<Products> productsList = response.body();
                    if(!productsList.isEmpty()){
                        Executors.newSingleThreadExecutor().execute(() -> {
                            databaseHelper.daoHelper().insertAllProducts(productsList);
                            getProducts();
                        });
                    }

                } else {
                    System.out.println("Response error: " + response.message());
                    Toast.makeText(MainActivity.this, response.message(), Toast.LENGTH_SHORT).show();
                }
                pDialog.dismiss();
            }

            @Override
            public void onFailure(retrofit2.Call<List<Products>> call, Throwable t) {
                t.printStackTrace();
                UIHelper.showErrorDialog(MainActivity.this, getString(R.string.error),getString(R.string.something_went_wrong),1);

                pDialog.dismiss();
                getProducts();
            }
        });
    }

    private void clickListeners() {
        binding.btnBarcode.setOnClickListener(view -> {
            scanCode();
        });

        binding.btnSynced.setOnClickListener(view -> {
            if (HttpWeb.isConnectingToInternet(this)) {
                getOnlineProducts();
            } else {
                UIHelper.showErrorDialog(this, getString(R.string.error), getString(R.string.internet_error), 1);
            }
        });

        binding.main.setOnClickListener(v -> {
            keyboardHide(v);
            binding.editText.clearFocus();
        });
    }

    private void keyboardHide(View view) {
        view = this.getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    private void scanCode() {
        ScanOptions options = new ScanOptions();
        options.setPrompt("Volume up to flash on");
        options.setBeepEnabled(true);
        options.setOrientationLocked(true);
        options.setCaptureActivity(CaptureAct.class);
        barLauncher.launch(options);
    }

    ActivityResultLauncher<ScanOptions> barLauncher = registerForActivityResult(new ScanContract(), result -> {
        if(result.getContents() != null){
            Log.d("SearchDebug", "Scan result: " + result.getContents());
            binding.editText.setText(result.getContents());
            filter(result.getContents());
        }
    });

    @Override
    protected void onResume() {
        super.onResume();
        getProducts();
    }
}