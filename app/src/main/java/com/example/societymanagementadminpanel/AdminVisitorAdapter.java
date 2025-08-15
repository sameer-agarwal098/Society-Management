package com.example.societymanagementadminpanel;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AdminVisitorAdapter extends RecyclerView.Adapter<AdminVisitorAdapter.ViewHolder> {
    private final List<AdminVisitor> visitorsList;
    private final Context context;

    public AdminVisitorAdapter(List<AdminVisitor> visitorsList,Context context) {
        this.visitorsList = visitorsList;
        this.context=context;
    }

    @NonNull
    @Override
    public AdminVisitorAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.visitor_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AdminVisitorAdapter.ViewHolder holder, int position) {
        AdminVisitor visitor = visitorsList.get(position);
        holder.visitor_name.setText(visitor.getVisitorName());
        holder.visit_date_and_time.setText(visitor.getVisitDateAndTime());

    }

    @Override
    public int getItemCount() {
        return visitorsList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView visitor_name;
        TextView visit_date_and_time;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            visitor_name = itemView.findViewById(R.id.visitor_name);
            visit_date_and_time = itemView.findViewById(R.id.visit_date);
        }
    }
}
