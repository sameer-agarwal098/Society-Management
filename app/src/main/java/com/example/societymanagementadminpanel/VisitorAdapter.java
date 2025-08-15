package com.example.societymanagementadminpanel;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class VisitorAdapter extends RecyclerView.Adapter<VisitorAdapter.ViewHolder> {
    private final List<Visitor> visitorList;
    private final Context context;

    public VisitorAdapter(List<Visitor> visitorList, Context context) {
        this.visitorList = visitorList;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.visitor_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Visitor visitor = visitorList.get(position);
        holder.bind(visitor);
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, DetailVisitorActivity.class);
            intent.putExtra("visitor_id", visitor.getVisitor_id());
            intent.putExtra("society_name", visitor.getSociety_name());
            intent.putExtra("visitor_name", visitor.getVisitor_name());
            intent.putExtra("visitor_mobile_no", visitor.getVisitor_mobile_no());
            intent.putExtra("block_no_to_visit", visitor.getBlock_no_to_visit());
            intent.putExtra("flat_no_to_visit", visitor.getFlat_no_to_visit());
            intent.putExtra("visitor_status", visitor.getVisitor_status());
            intent.putExtra("visit_date_and_time", visitor.getVisit_date_and_time());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return visitorList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView visitorNameTextView;
        private final TextView visitDateTextView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            visitorNameTextView = itemView.findViewById(R.id.visitor_name);
            visitDateTextView = itemView.findViewById(R.id.visit_date);
        }

        void bind(Visitor visitor){
            visitorNameTextView.setText(visitor.getVisitor_name());
            visitDateTextView.setText(visitor.getVisit_date_and_time());
        }
    }
}
