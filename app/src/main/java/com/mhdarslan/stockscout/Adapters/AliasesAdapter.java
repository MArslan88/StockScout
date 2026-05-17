package com.mhdarslan.stockscout.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mhdarslan.stockscout.R;

import java.util.List;

public class AliasesAdapter extends RecyclerView.Adapter<AliasesAdapter.ViewHolder> {
    List<String> aliasesList;

    public AliasesAdapter(List<String> aliasesList) {
        this.aliasesList = aliasesList;
    }

    @NonNull
    @Override
    public AliasesAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.aliases_item, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull AliasesAdapter.ViewHolder holder, int position) {
        String text = aliasesList.get(position);
        holder.aliasesTxt.setText(text);
    }

    @Override
    public int getItemCount() {
        return aliasesList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView aliasesTxt;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            aliasesTxt = itemView.findViewById(R.id.aliasesTxt);
        }
    }
}
