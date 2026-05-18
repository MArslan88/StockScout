package com.mhdarslan.stockscout.Adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mhdarslan.stockscout.Models.Products;
import com.mhdarslan.stockscout.R;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {
    Context context;
    List<Products> productsList;
    OnItemClick clickListener;

    public interface OnItemClick {
        void onClick(Products products);
    }

    public ProductAdapter(Context context, List<Products> productsList, OnItemClick clickListener) {
        this.context = context;
        this.productsList = productsList;
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public ProductAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(context).inflate(R.layout.product_item, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ProductAdapter.ViewHolder holder, int position) {
        Products model = productsList.get(position);
        holder.itemCodeTxt.setText(model.getItemCode());
        holder.itemNameTxt.setText(model.getName());
        holder.itemQty.setText("Qty: " + model.getOnHandQty());

        holder.itemView.setOnClickListener(view -> {
            if (clickListener != null) {
                clickListener.onClick(model);
            }
        });
    }

    @Override
    public int getItemCount() {
        return productsList.size();
    }

    public void filterList(List<Products> filteredList) {
        this.productsList = filteredList;
        notifyDataSetChanged();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView itemCodeTxt, itemNameTxt, itemQty;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            itemCodeTxt = itemView.findViewById(R.id.itemCodeTxt);
            itemNameTxt = itemView.findViewById(R.id.itemNameTxt);
            itemQty = itemView.findViewById(R.id.itemQty);
        }
    }
}
