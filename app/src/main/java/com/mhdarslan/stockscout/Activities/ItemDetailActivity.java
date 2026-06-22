package com.mhdarslan.stockscout.Activities;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.work.Constraints;
import androidx.work.ExistingWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.mhdarslan.stockscout.Adapters.AliasesAdapter;
import com.mhdarslan.stockscout.Connectivity.HttpWeb;
import com.mhdarslan.stockscout.DBHelper.DatabaseHelper;
import com.mhdarslan.stockscout.Helper.UIHelper;
import com.mhdarslan.stockscout.Models.ConfirmationModel;
import com.mhdarslan.stockscout.Models.PickModel;
import com.mhdarslan.stockscout.Models.Products;
import com.mhdarslan.stockscout.Models.StockUpdateRequest;
import com.mhdarslan.stockscout.R;
import com.mhdarslan.stockscout.Services.RetrofitClient;
import com.mhdarslan.stockscout.Utills.DateFormater;
import com.mhdarslan.stockscout.WorkManager.SyncWorker;
import com.mhdarslan.stockscout.databinding.ActivityItemDetailBinding;

import java.util.UUID;
import java.util.concurrent.Executors;

import cn.pedant.SweetAlert.SweetAlertDialog;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ItemDetailActivity extends AppCompatActivity {
    ActivityItemDetailBinding binding;
    Products product;
    AliasesAdapter aliasesAdapter;
    boolean syncStatus = true;
    DatabaseHelper databaseHelper;
    SweetAlertDialog pDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityItemDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.rvAliases.setLayoutManager(new LinearLayoutManager(this));
        product = getIntent().getParcelableExtra("product");
        databaseHelper = DatabaseHelper.getDb(this);
        dialogInit();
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
                PickModel pickModel = new PickModel();
                pickModel.setId(UUID.randomUUID().toString());
                pickModel.setItemCode(product.getItemCode());
                pickModel.setNewQuantity(product.getOnHandQty() - 1);
                pickModel.setTimestamp(DateFormater.getDate());
                pickModel.setSyncStatus(syncStatus);
//                if (HttpWeb.isConnectingToInternet(this)) {
//                    syncStatus = true;
//                    // send data in API
//                    pickModel.setSyncStatus(syncStatus);
//                    sendStockOnline(pickModel);
//                } else {
//                    offLineInventory(pickModel);
//                }
                offLineInventory(pickModel);

            } else {
                UIHelper.showErrorDialog(this, getString(R.string.warning), getString(R.string.insufficient_quantity),3);
            }
        });
    }

    private void offLineInventory(PickModel pickModel) {
        product.setOnHandQty(product.getOnHandQty() - 1);
        product.setUpdatedAt(DateFormater.getDate());

        ConfirmationModel confirmationModel = new ConfirmationModel(
                product.getName() + "(" + product.getItemCode() + ")",
                product.getUpdatedAt(),
                product.getOnHandQty(),
                syncStatus);
        Executors.newSingleThreadExecutor().execute(() -> {
            databaseHelper.daoHelper().updateProduct(product);
            databaseHelper.daoHelper().insertPickProduct(pickModel);
            
            // If the item was not synced instantly (offline), then it ensure WorkManager triggers as soon as internet is back
            if (!pickModel.isSyncStatus()) {
                triggerImmediateSync();
            }

            runOnUiThread(() -> {
                Intent intent = new Intent(this, PickActivity.class);
                intent.putExtra("confirmationModel", confirmationModel);
                startActivity(intent);
                finish();
            });
        });
    }

    private void sendStockOnline(PickModel pickModel) {
        pDialog.show();
        StockUpdateRequest request = new StockUpdateRequest(
                pickModel.getItemCode(),
                pickModel.getNewQuantity(),
                pickModel.getTimestamp());

        RetrofitClient.getApiService()
                .postStockUpdate(request)
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if (response.isSuccessful()) {

                            pickModel.setSyncStatus(true);
                            pDialog.dismiss();
                            offLineInventory(pickModel);

                        } else {
                            Log.e("API", "Failed: " + response.code());
                            syncStatus = false;
                            pDialog.dismiss();
                            pickModel.setSyncStatus(false);
                            offLineInventory(pickModel);
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        Log.e("API", t.getMessage());
                        syncStatus = false;
                        pDialog.dismiss();
                        pickModel.setSyncStatus(false);
                        offLineInventory(pickModel);
                    }
                });

    }

    private void dialogInit() {
        pDialog = new SweetAlertDialog(this, SweetAlertDialog.PROGRESS_TYPE);
        pDialog.getProgressHelper().setBarColor(Color.parseColor("#A5DC86"));
        pDialog.setTitleText("Loading");
        pDialog.setCancelable(false);
    }

    private void triggerImmediateSync() {
        Constraints constraints = new Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build();
        OneTimeWorkRequest syncRequest = new OneTimeWorkRequest.Builder(SyncWorker.class).setConstraints(constraints).build();
        WorkManager.getInstance(this).enqueueUniqueWork("ImmediateSync", ExistingWorkPolicy.KEEP, syncRequest);
    }
}