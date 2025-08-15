package com.example.societymanagementadminpanel;

import static android.content.ContentValues.TAG;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.societymanagementadminpanel.databinding.FragmentAmenitiesBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class AmenitiesFragment extends Fragment {
    private FragmentAmenitiesBinding binding;
    private AmenityAdapter amenityAdapter;
    private List<Amenity> amenityList;
    private final Context context = getContext();

    private final FirebaseFirestore database = FirebaseFirestore.getInstance();


    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment using View Binding
        binding = FragmentAmenitiesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {

        binding.floatingBtnAddAmenity.setOnClickListener(view1 -> {
            Intent intent = new Intent(getActivity(), AddAmenityActivity.class);
            startActivity(intent);
        });

        //Get the Current user ID
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        assert currentUser != null;
        String uid = currentUser.getUid();

        // Fetch amenities from Firestore and update the RecyclerView
        getAdminSocietyName(uid);

    }

    private void getAdminSocietyName(String uid) {
        database.collection("admin")
                .document(uid)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        // Document exists, now check if the field exists
                        if (documentSnapshot.contains("society_name")) {
                            // Check if the society_name field is null
                            String societyName = documentSnapshot.getString("society_name");
                            Log.w("Tag", "Society Name made by me: " + societyName);
                            if (Objects.equals(societyName, "")) {
                                Log.e("Tag", "Does not found any Society Name ");
                            } else {
                                fetchAmenitiesFromFirestore(societyName);
                            }

                        } else {
                            Log.e("Tag", "Does not found any Society Field ");
                        }
                    }
                }).addOnFailureListener(e -> Toast.makeText(requireContext(), e.getMessage(), Toast.LENGTH_SHORT).show());

    }

    @SuppressLint("NotifyDataSetChanged")
    private void fetchAmenitiesFromFirestore(String societyName) {
        database.collection("society")
                .whereEqualTo("society_name", societyName)  // Filter societies by name
                .addSnapshotListener((queryDocumentSnapshots, error) -> {
                    if (error != null) {
                        Log.e(TAG, "Listen failed: ", error);
                        Toast.makeText(requireContext(), "Failed to fetch societies", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (queryDocumentSnapshots != null) {
                        amenityList = new ArrayList<>();
                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            // For each matching society document, fetch amenities
                            database.collection("society")
                                    .document(document.getId())
                                    .collection("amenities")
                                    .document("amenity")
                                    .collection("amenity")
                                    .addSnapshotListener((amenitiesValue, amenityError) -> {
                                        if (amenityError != null) {
                                            Log.e(TAG, "Listen failed: ", amenityError);
                                            Toast.makeText(requireContext(), "Failed to fetch amenities", Toast.LENGTH_SHORT).show();
                                            return;
                                        }

                                        if (amenitiesValue != null) {
                                            amenityList.clear();
                                            for (DocumentSnapshot amenityDoc : amenitiesValue.getDocuments()) {
                                                Amenity amenity = amenityDoc.toObject(Amenity.class);
                                                if (amenity != null) {
                                                    amenityList.add(amenity);
                                                }
                                            }
                                            if (binding != null && binding.amenitiesRecyclerView != null) {
                                                // RecyclerView is not null, proceed with setting up adapter and layout manager
                                                LinearLayoutManager layoutManager = new LinearLayoutManager(context);
                                                binding.amenitiesRecyclerView.setLayoutManager(layoutManager);
                                                binding.amenitiesRecyclerView.setHasFixedSize(false);
                                                // Set adapter, etc.

                                                // Create and set adapter
                                                amenityAdapter = new AmenityAdapter(amenityList, amenity -> {
                                                    // Create an Intent to pass the detail of Amenity.
                                                    Intent intent = new Intent(getActivity(), DetailAmenityActivity.class);
                                                    intent.putExtra("amenityID", amenity.getAmenityID());
                                                    intent.putExtra("amenityName", amenity.getAmenityName());
                                                    intent.putExtra("amenityPrice", amenity.getAmenityPrice());
                                                    intent.putExtra("amenityState", amenity.getAmenityState());
                                                    startActivity(intent);

                                                });
                                                binding.amenitiesRecyclerView.setAdapter(amenityAdapter);
                                                binding.amenitiesRecyclerView.clearFocus();
                                                amenityAdapter.notifyDataSetChanged();
                                                if (amenityAdapter.getItemCount() == 0) {
                                                    binding.noDataTextView.setVisibility(View.VISIBLE);
                                                } else {
                                                    binding.noDataTextView.setVisibility(View.GONE);
                                                }
                                            } else {
                                                Log.e(TAG, "Binding or amenitiesRecyclerView is null");
                                            }
                                        }
                                    });
                        }
                    }
                });
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Release binding instance when the view hierarchy is destroyed
        binding = null;
    }
}