package com.example.societymanagementadminpanel;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AmenityAdapter extends RecyclerView.Adapter<AmenityAdapter.AmenityViewHolder> {
    private final List<Amenity> amenityList;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Amenity amenity);
    }

    public AmenityAdapter(List<Amenity> amenityList, OnItemClickListener listener) {
        this.amenityList = amenityList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AmenityViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.amenity_item, parent, false);
        return new AmenityViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AmenityViewHolder holder, int position) {
        Amenity amenity = amenityList.get(position);
        holder.bind(amenity, listener);
    }

    @Override
    public int getItemCount() {
        return amenityList.size();
    }

    public static class AmenityViewHolder extends RecyclerView.ViewHolder {
        private final TextView amenityNameTextView;
        private final TextView amenityStateTextView;
        private final TextView amenityPriceTextView;

        public AmenityViewHolder(@NonNull View itemView) {
            super(itemView);
            amenityNameTextView = itemView.findViewById(R.id.amenity_name);
            amenityStateTextView = itemView.findViewById(R.id.amenity_state);
            amenityPriceTextView = itemView.findViewById(R.id.amenity_price);
        }

        public void bind(final Amenity amenity, final OnItemClickListener listener) {
            amenityNameTextView.setText(amenity.getAmenityName());
            amenityStateTextView.setText(amenity.getAmenityState());
            amenityPriceTextView.setText(String.format("Price: %s", amenity.getAmenityPrice()));

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    listener.onItemClick(amenity);
                }
            });
        }
    }
}

