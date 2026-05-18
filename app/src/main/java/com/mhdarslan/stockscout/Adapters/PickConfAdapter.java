package com.mhdarslan.stockscout.Adapters;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mhdarslan.stockscout.Models.ConfirmationModel;
import com.mhdarslan.stockscout.R;
import com.mhdarslan.stockscout.Utills.DateFormater;

import java.util.List;

public class PickConfAdapter extends RecyclerView.Adapter<PickConfAdapter.ViewHolder> {
    List<ConfirmationModel> confirmationModelList;

    public PickConfAdapter(List<ConfirmationModel> confirmationModelList) {
        this.confirmationModelList = confirmationModelList;
    }

    @NonNull
    @Override
    public PickConfAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.pick_conf_item, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull PickConfAdapter.ViewHolder holder, int position) {
        ConfirmationModel model = confirmationModelList.get(position);

        holder.dataTxt.setVisibility(VISIBLE);
        holder.lnr_status.setVisibility(GONE);

        switch (position){
            case 0:
                holder.nameTxt.setText("Item");
                holder.dataTxt.setText(model.getItem());
                break;
            case 1:
                holder.nameTxt.setText("New Quantity");
                holder.dataTxt.setText(String.valueOf(model.getQuantity()));
                break;
            case 2:
                holder.nameTxt.setText("Pick Time");
                holder.dataTxt.setText(DateFormater.formatUtcDate(model.getTime()));
                break;
            case 3:
                holder.nameTxt.setText("Sync Status");
                holder.dataTxt.setText("Synced");
                holder.dataTxt.setVisibility(GONE);
                if(model.isStatus()){
                    holder.lnr_status.setVisibility(GONE);
                    holder.dataTxt.setVisibility(VISIBLE);

                } else {
                    holder.lnr_status.setVisibility(VISIBLE);
                    holder.dataTxt.setVisibility(GONE);
                }
                break;
        }
    }

    @Override
    public int getItemCount() {
        return confirmationModelList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView nameTxt, dataTxt;
        LinearLayout lnr_status;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTxt = itemView.findViewById(R.id.nameTxt);
            dataTxt = itemView.findViewById(R.id.dataTxt);
            lnr_status = itemView.findViewById(R.id.lnr_status);
        }
    }
}
