package com.mhdarslan.stockscout.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.mhdarslan.stockscout.DBHelper.DatabaseHelper;
import com.mhdarslan.stockscout.Helper.UIHelper;
import com.mhdarslan.stockscout.MainActivity;
import com.mhdarslan.stockscout.Models.Products;
import com.mhdarslan.stockscout.R;
import com.mhdarslan.stockscout.Services.RetrofitClient;
import com.mhdarslan.stockscout.databinding.ActivitySplashBinding;

import java.util.List;
import java.util.concurrent.Executors;

public class SplashActivity extends AppCompatActivity {
    ActivitySplashBinding binding;
    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());


        databaseHelper = DatabaseHelper.getDb(this);
        logoAnimation();

        Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                mainLogic();
            }
        }, 2000);


    }

    private void mainLogic() {
        Executors.newSingleThreadExecutor().execute(() -> {
            boolean isEmpty = databaseHelper.daoHelper().getAllProducts().isEmpty();
            runOnUiThread(() -> {
                if(isEmpty){
                    // if database is empty then only fetch the products
                    getProducts();
                } else {
                    loadScreen();
                }
            });
        });
    }

    private void getProducts() {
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
                    UIHelper.showLongToast(SplashActivity.this, response.message());
                }
                loadScreen();
            }

            @Override
            public void onFailure(retrofit2.Call<List<Products>> call, Throwable t) {
                t.printStackTrace();
                UIHelper.showShortToast(SplashActivity.this, "Something wrong, or check your internet and open app again");
                loadScreen();
            }
        });
    }

    private void loadScreen() {
        Intent intent = new Intent(SplashActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    private void logoAnimation() {
        Animation logoAnim = AnimationUtils.loadAnimation(this, R.anim.logo_bounce_fade);
        binding.logo.startAnimation(logoAnim);
    }
}