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

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ServiceBookingReqsAdapter extends RecyclerView.Adapter<ServiceBookingReqsAdapter.ViewHolder> {
    private final List<BookingReqAmenityActivity.ServiceRequest> serviceRequestList;

    public ServiceBookingReqsAdapter(List<BookingReqAmenityActivity.ServiceRequest> serviceRequestList) {
        this.serviceRequestList = serviceRequestList;
    }

    @NonNull
    @Override
    public ServiceBookingReqsAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.service_req_layout, parent, false);
        return new ServiceBookingReqsAdapter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ServiceBookingReqsAdapter.ViewHolder holder, int position) {
        BookingReqAmenityActivity.ServiceRequest serviceRequest = serviceRequestList.get(position);
        holder.bind(serviceRequest);
//        holder.itemView.setOnLongClickListener(view -> {
//            if (bookingRequest.getRequestApproved()){
//                Toast.makeText(context, "Request is already approved", Toast.LENGTH_SHORT).show();
//            } else {
//                AlertDialog.Builder builder = new AlertDialog.Builder(context);
//                builder.setTitle("Approve Request").setMessage("Are you sure you want to approve amenity booking request?")
//                        .setPositiveButton("Yes", (dialog, which) -> {
//                            FirebaseFirestore db = FirebaseFirestore.getInstance();
//                            Map<String, Object> updates = new HashMap<>();
//                            updates.put("requestApproved", true);
//                            updates.put("amenityState", "Booked");
//                            db.collection("booking_requests").document(serviceRequest.getRequestId()).update(updates)
//                                    .addOnSuccessListener(unused -> Toast.makeText(context, "Request approved successfully", Toast.LENGTH_SHORT).show())
//                                    .addOnFailureListener(e -> Toast.makeText(context, "Request approved failed :(", Toast.LENGTH_SHORT).show());
//                        })
//                        .setNegativeButton("No", (dialog, which) -> dialog.dismiss());
//                AlertDialog alert = builder.create();
//                alert.show();
//            }
//            return true;
//        });
    }

    @Override
    public int getItemCount() {
        return serviceRequestList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvServiceType, serviceDate, username, description, serviceTimeStamp;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            serviceTimeStamp = itemView.findViewById(R.id.serviceTimeStamp);
            tvServiceType = itemView.findViewById(R.id.serviceType);
            serviceDate = itemView.findViewById(R.id.bookDate);
            username = itemView.findViewById(R.id.user_name);
            description = itemView.findViewById(R.id.serviceDescription);
        }

        void bind(BookingReqAmenityActivity.ServiceRequest serviceRequest) {
            tvServiceType.setText(serviceRequest.getServiceType());
            serviceDate.setText(serviceRequest.getServiceDate());
            username.setText(serviceRequest.getUsername());
            description.setText(serviceRequest.getServiceDescription());
            serviceTimeStamp.setText(serviceRequest.getTimeStamp());
        }
    }
}
