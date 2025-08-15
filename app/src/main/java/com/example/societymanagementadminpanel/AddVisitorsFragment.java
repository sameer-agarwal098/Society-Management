package com.example.societymanagementadminpanel;

import static android.content.Context.MODE_PRIVATE;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.societymanagementadminpanel.databinding.FragmentAddVisitorsBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public class AddVisitorsFragment extends Fragment {
    private FragmentAddVisitorsBinding binding;
    private final FirebaseFirestore database = FirebaseFirestore.getInstance();

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentAddVisitorsBinding.inflate(inflater, container, false);
        return binding.getRoot();

    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // spinner set up
        final List<String> spinnerItems = new ArrayList<>();
        spinnerItems.add("Inside");
        spinnerItems.add("Outside");
        // Initialize Spinner adapter with the custom layout
        final ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, spinnerItems);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.visitorStatusSpinner.setAdapter(adapter);

        // Set default value
        binding.visitorStatusSpinner.setSelection(spinnerItems.indexOf("Inside"));

        binding.btnLogOut.setOnClickListener(view1 -> {
            FirebaseAuth.getInstance().signOut();
            SharedPreferences sharedPreferences = requireContext().getSharedPreferences("userAccount", MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.clear();
            editor.apply();
            Intent intent = new Intent(requireContext(), LoginAs.class);
            startActivity(intent);
            requireActivity().finish();
        });
        binding.btnAddVisitorDetail.setOnClickListener(view1 -> {
            // name validation
            {
                if (TextUtils.isEmpty(binding.visitorName.getText().toString()) || TextUtils.isEmpty(binding.visitorNumber.getText().toString()) || TextUtils.isEmpty(binding.flatNo.getText().toString()) || TextUtils.isEmpty(binding.blockNo.getText().toString())) {
                    Toast.makeText(requireContext(), "Please fill in all the fields", Toast.LENGTH_SHORT).show();
                } else {
                    FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
                    assert currentUser != null;
                    String uid = currentUser.getUid();

                    database.collection("security")
                            .document(uid)
                            .get()
                            .addOnSuccessListener(documentSnapshot -> {
                                if (documentSnapshot.exists()) {
                                    if (documentSnapshot.contains("society_name")) {
                                        // Check if the society_name field is null
                                        String societyName = documentSnapshot.getString("society_name");
                                        addVisitorDetail(binding.visitorName.getText().toString(), binding.visitorNumber.getText().toString(), binding.flatNo.getText().toString(), binding.blockNo.getText().toString(), binding.visitorStatusSpinner.getSelectedItem().toString(), societyName);
                                        Log.w("Tag", "Society Name:" + societyName);
                                        if (Objects.equals(societyName, "")) {
                                            Log.e("Tag", "Does not found any Society Name ");
                                        }
                                    } else {
                                        Log.e("Tag", "Does not found any Society Field ");
                                    }
                                }
                            }).addOnFailureListener(e -> Toast.makeText(requireContext(), e.getMessage(), Toast.LENGTH_SHORT).show());
                }
            }
        });

    }

    private void addVisitorDetail(String visitorName, String phoneNo, String flatNo, String blockNo, String status, String societyName) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault());
        Date currentDate = new Date();
        String dateAndTime = dateFormat.format(currentDate);

        // Generate a unique ID for the Visitor
        String visitorID = database.collection("visitors").document().getId();

        // Create a new document in the "users" collection with UID as document ID
        Map<String, Object> userData = new HashMap<>();
        userData.put("society_name", societyName);
        userData.put("visitor_name", visitorName);
        userData.put("visitor_mobile_no", phoneNo);
        userData.put("block_no_to_visit", blockNo);
        userData.put("flat_no_to_visit", flatNo);
        userData.put("visitor_status", status);
        userData.put("visit_date_and_time", dateAndTime);
        userData.put("visitor_id", visitorID);


        database.collection("visitors").document(visitorID)
                .set(userData)
                .addOnSuccessListener(aVoid -> {
                    // Data successfully written to Firestore
                    Toast.makeText(requireContext(), "Visitor details added successfully", Toast.LENGTH_SHORT).show();
//                    if (isAdded() && getContext() != null) {
//                        Intent intent = new Intent(requireContext(), MainActivitySecurity.class);
//                        startActivity(intent);
//                        requireActivity().finish();
//                    }
                    binding.visitorName.setText("");
                    binding.visitorNumber.setText("");
                    binding.flatNo.setText("");
                    binding.blockNo.setText("");
                    binding.blockNo.setText("");
                })
                .addOnFailureListener(e -> {
                    // Error writing data to Firestore
                    Toast.makeText(requireContext(), "Failed to visitor account details", Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Release binding instance when the view hierarchy is destroyed
        binding = null;
    }
}