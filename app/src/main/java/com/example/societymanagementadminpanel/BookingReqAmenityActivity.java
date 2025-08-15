package com.example.societymanagementadminpanel;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

public class BookingReqAmenityActivity extends AppCompatActivity {
    RecyclerView booking_req_rv, service_req_rv;
    FirebaseFirestore db = FirebaseFirestore.getInstance();
    String userId = Objects.requireNonNull(FirebaseAuth.getInstance().getCurrentUser()).getUid();
    TextView noDataTextView;
    boolean isAmenityDataNull = false;
    private AmenityBookingReqsAdapter amenityBookingReqsAdapter;
    private ServiceBookingReqsAdapter serviceBookingReqsAdapter;
    private List<BookingRequest> bookingRequestList;
    private List<ServiceRequest> serviceRequestList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_req_amenity);
        booking_req_rv = findViewById(R.id.booking_req_rv);
        service_req_rv = findViewById(R.id.service_req_rv);
        noDataTextView = findViewById(R.id.noDataTextView);
        bookingRequestList = new ArrayList<>();
        serviceRequestList = new ArrayList<>();

        // amenities
//        db.collection("admin").document(userId).get()
//                .addOnSuccessListener(documentSnapshot -> {
//                    String societyName = documentSnapshot.getString("society_name");
//                    db.collection("booking_requests").get()
//                            .addOnSuccessListener(queryDocumentSnapshots -> {
//                                for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
//                                    assert societyName != null;
//                                    if (societyName.equals(document.getString("societyName"))) {
//                                        String amenity_name = document.getString("amenityName");
//                                        String amenity_state = document.getString("amenityState");
//                                        String booking_date = document.getString("bookingDate");
//                                        boolean request_approved = Boolean.TRUE.equals(document.getBoolean("requestApproved"));
//                                        String user_name = document.getString("username");
//                                        String request_id = document.getString("requestId");
//                                        BookingRequest data = new BookingRequest(amenity_name, amenity_state, booking_date, request_approved, user_name, request_id);
//                                        bookingRequestList.add(data);
//                                    }
//                                }
//                                booking_req_rv.setLayoutManager(new LinearLayoutManager(this));
//                                amenityBookingReqsAdapter = new AmenityBookingReqsAdapter(bookingRequestList, this);
//                                booking_req_rv.setAdapter(amenityBookingReqsAdapter);
//                                amenityBookingReqsAdapter.notifyDataSetChanged();
//                                if (amenityBookingReqsAdapter.getItemCount() != 0) {
//                                    noDataTextView.setVisibility(View.GONE);
//                                } else {
//                                    isAmenityDataNull = true;
//                                }
//                            })
//                            .addOnFailureListener(e -> Toast.makeText(BookingReqAmenityActivity.this, "Failed to fetch data :(", Toast.LENGTH_SHORT).show());
//                })
//                .addOnFailureListener(e -> Toast.makeText(BookingReqAmenityActivity.this, "Try again :(", Toast.LENGTH_SHORT).show());

        db.collection("admin").document(userId).addSnapshotListener((documentSnapshot, error) -> {
            if (error != null) {
                Log.e("BookingReqAmenityActivity", "Error fetching admin document", error);
                return;
            }
            if (documentSnapshot != null && documentSnapshot.exists()) {
                String societyName = documentSnapshot.getString("society_name");
                db.collection("booking_requests").whereEqualTo("societyName", societyName).addSnapshotListener((queryDocumentSnapshots, error1) -> {
                    if (error1 != null) {
                        Log.e("BookingReqAmenityActivity", "Error fetching booking requests", error1);
                        return;
                    }
                    bookingRequestList.clear();
                    assert queryDocumentSnapshots != null;
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        String amenity_name = document.getString("amenityName");
                        String amenity_state = document.getString("amenityState");
                        String booking_date = document.getString("bookingDate");
                        String date = document.getString("date");
                        String timeStamp = date != null ? date : "N/A";
                        boolean request_approved = Boolean.TRUE.equals(document.getBoolean("requestApproved"));
                        String user_name = document.getString("username");
                        String request_id = document.getString("requestId");
                        BookingRequest data = new BookingRequest(amenity_name, amenity_state, booking_date, timeStamp, request_approved, user_name, request_id);
                        bookingRequestList.add(data);
                    }
                    booking_req_rv.setLayoutManager(new LinearLayoutManager(this));
                    amenityBookingReqsAdapter = new AmenityBookingReqsAdapter(bookingRequestList, this);
                    booking_req_rv.setAdapter(amenityBookingReqsAdapter);
                    amenityBookingReqsAdapter.notifyDataSetChanged();
                    if (bookingRequestList.isEmpty()) {
                        noDataTextView.setVisibility(View.VISIBLE);
                    } else {
                        noDataTextView.setVisibility(View.GONE);
                    }
                });
            }
        });

        // services
//        db.collection("admin").document(userId).get()
//                .addOnSuccessListener(documentSnapshot -> {
//                    String societyName = documentSnapshot.getString("society_name");
//                    db.collection("services").whereEqualTo("society_name", societyName)
//                            .addSnapshotListener((value, error) -> {
//                                if (error != null) {
//                                    Log.e("PaymentViewActivity", "Error fetching payment data", error);
//                                    return;
//                                }
//                                assert value != null;
//                                for (QueryDocumentSnapshot documentSnapshot1 : value){
//                                    String userName = documentSnapshot1.getString("user_name");
//                                    String date = documentSnapshot1.getString("date");
//                                    String type = documentSnapshot1.getString("service_type");
//                                    String description = documentSnapshot1.getString("service_description");
//                                    ServiceRequest data = new ServiceRequest(type, date, description, userName);
//                                    serviceRequestList.add(data);
//                                }
//                                service_req_rv.setLayoutManager(new LinearLayoutManager(this));
//                                serviceBookingReqsAdapter = new ServiceBookingReqsAdapter(serviceRequestList);
//                                service_req_rv.setAdapter(serviceBookingReqsAdapter);
//                                serviceBookingReqsAdapter.notifyDataSetChanged();
//                                if (serviceBookingReqsAdapter.getItemCount() != 0) {
//                                    noDataTextView.setVisibility(View.GONE);
//                                } else {
//                                    if (isAmenityDataNull){
//                                        noDataTextView.setVisibility(View.VISIBLE);
//                                    }
//                                }
//                            });
//                }).addOnFailureListener(e -> {
//                    Log.d("TAG", "onCreate: Society name not fetched");
//                });

        db.collection("admin").document(userId).addSnapshotListener((documentSnapshot, error) -> {
            if (error != null) {
                Log.e("PaymentViewActivity", "Error fetching admin document", error);
                return;
            }
            if (documentSnapshot != null && documentSnapshot.exists()) {
                String societyName = documentSnapshot.getString("society_name");
                db.collection("services").whereEqualTo("society_name", societyName)
                        .addSnapshotListener((value, error1) -> {
                            if (error1 != null) {
                                Log.e("PaymentViewActivity", "Error fetching service requests", error1);
                                return;
                            }
                            serviceRequestList.clear();
                            for (QueryDocumentSnapshot documentSnapshot1 : Objects.requireNonNull(value)) {
                                String userName = documentSnapshot1.getString("user_name");
                                String date = documentSnapshot1.getString("booking_date");
                                String timeStamp = Objects.requireNonNull(documentSnapshot1.getString("date"));
                                String type = documentSnapshot1.getString("service_type");
                                String description = documentSnapshot1.getString("service_description");
                                ServiceRequest data = new ServiceRequest(type, date, timeStamp, description, userName);
                                serviceRequestList.add(data);
                            }
                            service_req_rv.setLayoutManager(new LinearLayoutManager(this));
                            serviceBookingReqsAdapter = new ServiceBookingReqsAdapter(serviceRequestList);
                            service_req_rv.setAdapter(serviceBookingReqsAdapter);
                            serviceBookingReqsAdapter.notifyDataSetChanged();
                            if (serviceBookingReqsAdapter.getItemCount() != 0) {
                                noDataTextView.setVisibility(View.GONE);
                            } else {
                                if (isAmenityDataNull){
                                    noDataTextView.setVisibility(View.VISIBLE);
                                }
                            }
                        });
            } else {
                Log.d("PaymentViewActivity", "Society name not fetched");
            }
        });

    }

    public static class ServiceRequest {
        private String serviceType, serviceDate, timeStamp, serviceDescription, username;
        public ServiceRequest() {
        }
        public ServiceRequest(String serviceType, String serviceDate, String timeStamp, String serviceDescription, String username) {
            this.serviceType = serviceType;
            this.serviceDate = serviceDate;
            this.timeStamp = timeStamp;
            this.serviceDescription = serviceDescription;
            this.username = username;
        }
        public String getServiceType() {
            return serviceType;
        }
        public String getServiceDate() {
            return serviceDate;
        }
        public String getServiceDescription() {
            return serviceDescription;
        }
        public String getUsername() {
            return username;
        }
        public String getTimeStamp() {
            return timeStamp;
        }
    }
    public static class BookingRequest {
        private String amenityName, amenityState, bookingDate, timeStamp, username, requestId;
        private boolean requestApproved;

        public BookingRequest() {
        }

        public BookingRequest(String amenityName, String amenityState, String bookingDate, String timeStamp, boolean requestApproved, String username, String requestId) {
            this.amenityName = amenityName;
            this.amenityState = amenityState;
            this.bookingDate = bookingDate;
            this.timeStamp = timeStamp;
            this.requestApproved = requestApproved;
            this.username = username;
            this.requestId = requestId;
        }

        public String getAmenityName() {
            return amenityName;
        }
        public String getAmenityState() {
            return amenityState;
        }
        public String getBookingDate() {
            return bookingDate;
        }
        public String getTimeStamp() {
            return timeStamp;
        }
        public boolean getRequestApproved() {
            return requestApproved;
        }
        public String getRequestId() {
            return requestId;
        }
        public String getUsername() {
            return username;
        }
    }
}