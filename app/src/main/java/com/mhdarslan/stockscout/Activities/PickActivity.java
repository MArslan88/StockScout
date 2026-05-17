package com.mhdarslan.stockscout.Activities;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.mhdarslan.stockscout.Adapters.PickConfAdapter;
import com.mhdarslan.stockscout.Models.PickUiModel;
import com.mhdarslan.stockscout.R;
import com.mhdarslan.stockscout.databinding.ActivityPickBinding;

import java.util.ArrayList;
import java.util.List;

public class PickActivity extends AppCompatActivity {
    ActivityPickBinding binding;
    String item, time;
    int quantity;
    boolean status;
    PickUiModel pickUiModel;
    List<PickUiModel> pickUiModelList;
    PickConfAdapter pickConfAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPickBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        getData();
        clickListeners();
    }

    private void getData() {
        pickUiModelList = new ArrayList<>();

        pickUiModel = getIntent().getParcelableExtra("pickUiModel");

        if(pickUiModel != null){
            pickUiModelList.add(pickUiModel);
            pickUiModelList.add(pickUiModel);
            pickUiModelList.add(pickUiModel);
            pickUiModelList.add(pickUiModel);

            binding.rvPickDetail.setLayoutManager(new LinearLayoutManager(this));
            pickConfAdapter = new PickConfAdapter(pickUiModelList);
            binding.rvPickDetail.setAdapter(pickConfAdapter);
        }




    }

    private void clickListeners() {
        binding.btnOk.setOnClickListener(view -> {
            finish();
        });
    }
}