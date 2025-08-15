package com.example.societymanagementadminpanel;

import static android.content.ContentValues.TAG;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.societymanagementadminpanel.databinding.FragmentPaymentAndServicesBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

public class PaymentAndServicesFragment extends Fragment {
    private FragmentPaymentAndServicesBinding binding;
    private final FirebaseFirestore database = FirebaseFirestore.getInstance();
    private final String userId = Objects.requireNonNull(FirebaseAuth.getInstance().getCurrentUser()).getUid();

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentPaymentAndServicesBinding.inflate(inflater, container, false);
        {
            database.collection("admin").document(userId).get().addOnSuccessListener(documentSnapshot -> {
                String societyName = documentSnapshot.getString("society_name");
                database.collection("users").whereEqualTo("society_name", societyName).addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Log.e(TAG, "Error fetching users: ", error);
                        return;
                    }
                    List<String> userList = new ArrayList<>();
                    if (value != null) {
                        for (QueryDocumentSnapshot document : value) {
                            String userName = document.getString("user_name");
                            if (userName != null) {
                                userList.add(userName);
                            } else {
                                Log.d(TAG, "onCreateView: null" + userList);
                            }
                        }
                    } else {
                        Log.d(TAG, "onCreateView: null");
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, userList);
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    binding.payerName.setAdapter(adapter);
                });
            }).addOnFailureListener(e -> Log.d(TAG, "onCreateView: failed to fetch admin details"));
        }
//        binding.btnViewServiceRequest.setOnClickListener(view -> {
//            Intent intent = new Intent(requireContext(), ViewServiceRequestActivity.class);
//            startActivity(intent);
//
//        });

        binding.btnAddPaymentDetail.setOnClickListener(view -> {
            String pName = binding.payerName.getSelectedItem().toString();
            String pFlatNo = binding.payerFlatNo.getText().toString();
            String pBlockNo = binding.payerBlockNo.getText().toString();
            String pAmount = binding.payerAmount.getText().toString();
            if (!pName.isEmpty() && !pFlatNo.isEmpty() && !pBlockNo.isEmpty() && !pAmount.isEmpty()) {
                Random random = new Random();
                int rNo = random.nextInt(90000) + 10000;
                String receiptNo = String.valueOf(rNo);
                database.collection("admin").document(userId).get().addOnSuccessListener(documentSnapshot -> {
                    String societyName = documentSnapshot.getString("society_name");
                    String userName = documentSnapshot.getString("user_name");
                    Map<String, Object> payment = new HashMap<>();
                    payment.put("society_name", societyName);
                    payment.put("admin_name", userName);
                    payment.put("date", getCurrentDate());
                    payment.put("receipt_no", receiptNo);
                    payment.put("payer_name", pName);
                    payment.put("payer_flat_no", pFlatNo);
                    payment.put("payer_block_no", pBlockNo);
                    payment.put("payment_amount", pAmount);
                    database.collection("payments").add(payment)
                            .addOnSuccessListener(documentReference -> Toast.makeText(requireContext(), "Payment details added successfully", Toast.LENGTH_SHORT).show()).addOnFailureListener(e -> Toast.makeText(requireContext(), "Failed to add payment details :(", Toast.LENGTH_SHORT).show());
                }).addOnFailureListener(e -> Log.d(TAG, "onCreateView: failed to fetch admin details"));
            } else {
                Toast.makeText(requireContext(), "Please fill all Field", Toast.LENGTH_SHORT).show();
            }
        });
        return binding.getRoot();
    }

    private String getCurrentDate() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
        return dateFormat.format(new Date());
    }
}