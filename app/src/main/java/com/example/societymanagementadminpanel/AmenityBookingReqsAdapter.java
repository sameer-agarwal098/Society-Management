package com.example.societymanagementadminpanel;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AmenityBookingReqsAdapter extends RecyclerView.Adapter<AmenityBookingReqsAdapter.ViewHolder> {
private final List<BookingReqAmenityActivity.BookingRequest> bookingRequestList;
private final Context context;

    public AmenityBookingReqsAdapter(List<BookingReqAmenityActivity.BookingRequest> bookingRequestList, Context context) {
        this.bookingRequestList = bookingRequestList;
        this.context = context;
    }

    @NonNull
    @Override
    public AmenityBookingReqsAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.booking_req_layout, parent, false);
        return new AmenityBookingReqsAdapter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AmenityBookingReqsAdapter.ViewHolder holder, int position) {
        BookingReqAmenityActivity.BookingRequest bookingRequest = bookingRequestList.get(position);
        holder.bind(bookingRequest);
        holder.itemView.setOnLongClickListener(view -> {
            if (bookingRequest.getRequestApproved()){
                Toast.makeText(context, "Request is already approved", Toast.LENGTH_SHORT).show();
            } else {
                AlertDialog.Builder builder = new AlertDialog.Builder(context);
                builder.setTitle("Approve Request").setMessage("Are you sure you want to approve amenity booking request?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            FirebaseFirestore db = FirebaseFirestore.getInstance();
                            Map<String, Object> updates = new HashMap<>();
                            updates.put("requestApproved", true);
                            updates.put("amenityState", "Booked");
                            db.collection("booking_requests").document(bookingRequest.getRequestId()).update(updates)
                                .addOnSuccessListener(unused -> Toast.makeText(context, "Request approved successfully", Toast.LENGTH_SHORT).show())
                                .addOnFailureListener(e -> Toast.makeText(context, "Request approved failed :(", Toast.LENGTH_SHORT).show());
                        })
                        .setNegativeButton("No", (dialog, which) -> dialog.dismiss());
                AlertDialog alert = builder.create();
                alert.show();
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return bookingRequestList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvAmenityName, amenityState, bookingDate, memberName, amenityTimeStamp;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            amenityTimeStamp = itemView.findViewById(R.id.amenityTimeStamp);
            tvAmenityName = itemView.findViewById(R.id.amenityName);
            amenityState = itemView.findViewById(R.id.amenityState);
            bookingDate = itemView.findViewById(R.id.bookingDate);
            memberName = itemView.findViewById(R.id.memberName);
        }

        void bind(BookingReqAmenityActivity.BookingRequest bookingRequest) {
            tvAmenityName.setText(bookingRequest.getAmenityName());
            amenityState.setText(bookingRequest.getAmenityState());
            bookingDate.setText(bookingRequest.getBookingDate());
            memberName.setText(bookingRequest.getUsername());
            amenityTimeStamp.setText(bookingRequest.getTimeStamp());
        }
    }
}
