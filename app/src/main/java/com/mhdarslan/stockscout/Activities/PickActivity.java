package com.mhdarslan.stockscout.Activities;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.mhdarslan.stockscout.Adapters.PickConfAdapter;
import com.mhdarslan.stockscout.Helper.UIHelper;
import com.mhdarslan.stockscout.Models.ConfirmationModel;
import com.mhdarslan.stockscout.databinding.ActivityPickBinding;

import java.util.ArrayList;
import java.util.List;

public class PickActivity extends AppCompatActivity {
    ActivityPickBinding binding;
    String item, time;
    int quantity;
    boolean status;
    ConfirmationModel confirmationModel;
    List<ConfirmationModel> confirmationModelList;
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
        confirmationModelList = new ArrayList<>();
        confirmationModel = getIntent().getParcelableExtra("confirmationModel");

        if(confirmationModel != null){
            if(!confirmationModel.isStatus()){
                UIHelper.showShortToast(PickActivity.this, "Offline, pending sync");
            }
            confirmationModelList.add(confirmationModel);
            confirmationModelList.add(confirmationModel);
            confirmationModelList.add(confirmationModel);
            confirmationModelList.add(confirmationModel);

            binding.rvPickDetail.setLayoutManager(new LinearLayoutManager(this));
            pickConfAdapter = new PickConfAdapter(confirmationModelList);
            binding.rvPickDetail.setAdapter(pickConfAdapter);
        }




    }

    private void clickListeners() {
        binding.btnOk.setOnClickListener(view -> {
            finish();
        });
    }
}