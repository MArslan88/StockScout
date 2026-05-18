package com.mhdarslan.stockscout.WorkManager;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.mhdarslan.stockscout.DBHelper.DatabaseHelper;
import com.mhdarslan.stockscout.Models.PickModel;
import com.mhdarslan.stockscout.Models.StockUpdateRequest;
import com.mhdarslan.stockscout.Services.RetrofitClient;

import java.util.List;

import retrofit2.Response;

public class SyncWorker extends Worker {
    private static final String TAG = "SyncWorker";
    private static final Object SYNC_LOCK = new Object();

    public SyncWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        synchronized (SYNC_LOCK) {
            Log.d(TAG, "Sync started...");
            DatabaseHelper databaseHelper = DatabaseHelper.getDb(getApplicationContext());

            List<PickModel> unsyncedProducts = databaseHelper.daoHelper().getPickProductsByStatus(0);

            if (unsyncedProducts == null || unsyncedProducts.isEmpty()) {
                Log.d(TAG, "No unsynced products found.");
                return Result.success();
            }

            boolean allSuccessful = true;
            int syncedCount = 0;

            for (PickModel pick : unsyncedProducts) {
                try {
                    StockUpdateRequest request = new StockUpdateRequest(
                            pick.getItemCode(),
                            pick.getNewQuantity(),
                            pick.getTimestamp()
                    );

                    Response<Void> response = RetrofitClient.getApiService().postStockUpdate(request).execute();

                    if (response.isSuccessful()) {
                        pick.setSyncStatus(true);
                        databaseHelper.daoHelper().updatePickProduct(pick);
                        Log.d(TAG, "Synced item: " + pick.getItemCode());
                        syncedCount++;
                    } else {
                        Log.e(TAG, "Failed to sync item: " + pick.getItemCode() + " - " + response.message());
                        allSuccessful = false;
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Error syncing item: " + pick.getItemCode(), e);
                    allSuccessful = false;
                }
            }

            if (syncedCount > 0) {
                showToast("Data synced successfully: " + syncedCount + " items updated.");
            }

            if (allSuccessful) {
                return Result.success();
            } else {
                return Result.retry();
            }
        }
    }

    private void showToast(String message) {
        new Handler(Looper.getMainLooper()).post(() ->
                Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show());
    }
}
