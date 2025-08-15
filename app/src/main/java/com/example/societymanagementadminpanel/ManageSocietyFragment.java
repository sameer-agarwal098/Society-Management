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
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.societymanagementadminpanel.databinding.FragmentManageSocietyBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.Objects;

public class ManageSocietyFragment extends Fragment {
    private FragmentManageSocietyBinding binding;
    private FirebaseFirestore database;
    String adminName;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment using View Binding
        binding = FragmentManageSocietyBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        database = FirebaseFirestore.getInstance();

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        assert currentUser != null;
        String uid = currentUser.getUid();

        database.collection("admin").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        if (documentSnapshot.contains("society_name") && documentSnapshot.contains("user_name")) {
                            String societyName = documentSnapshot.getString("society_name");
                            adminName = documentSnapshot.getString("user_name");
                            binding.societyHeadName.setText(adminName);
                            binding.societyHeadName.setEnabled(false);
                            Log.w("Tag", "Society Name:" + societyName);
                            Log.w("Tag", "Admin Name:" + adminName);
                            if (Objects.equals(societyName, "")) {
                                binding.addDetailLayout.setVisibility(View.VISIBLE);
                                binding.showDetailLayout.setVisibility(View.GONE);
                            } else {
                                binding.showDetailLayout.setVisibility(View.VISIBLE);
                                binding.addDetailLayout.setVisibility(View.GONE);

                                if (binding != null) {
                                    fetchSocietyData(societyName);
                                } else {
                                    Log.e("TAG", "Binding is null when calling fetchSocietyData()");
                                }

                            }

                        } else {
                            binding.addDetailLayout.setVisibility(View.VISIBLE);
                            binding.showDetailLayout.setVisibility(View.GONE);
                        }
                    }
                }).addOnFailureListener(e -> Toast.makeText(requireContext(), e.getMessage(), Toast.LENGTH_SHORT).show());

        // Button click listener to add society
        binding.btnAddSociety.setOnClickListener(view1 -> {
            String society_name = Objects.requireNonNull(binding.societyName.getText()).toString().trim();
            String security_head_name = Objects.requireNonNull(binding.securityHeadName.getText()).toString().trim();
            String city = Objects.requireNonNull(binding.societyCity.getText()).toString().trim();

            if (TextUtils.isEmpty(society_name) || TextUtils.isEmpty(adminName) || TextUtils.isEmpty(security_head_name) || TextUtils.isEmpty(city)) {
                Toast.makeText(requireContext(), "Please fill in all the fields", Toast.LENGTH_SHORT).show();
            } else {
                checkSocietyExists(society_name, adminName, security_head_name, city);
            }
        });
        binding.btnLogOut.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            SharedPreferences sharedPreferences = requireContext().getSharedPreferences("userAccount", MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.clear();
            editor.apply();
            Intent intent = new Intent(requireContext(), LoginAs.class);
            startActivity(intent);
            requireActivity().finish();
        });
        binding.amenityNotification.setOnClickListener(view1 -> {
            Intent intent = new Intent(requireContext(), BookingReqAmenityActivity.class);
            startActivity(intent);
        });
    }

    // Check if the society already exists in Firestore
    private void checkSocietyExists(String society_name, String admin_name, String security_head_name, String city) {
        database.collection("society")
                .whereEqualTo("society_name", society_name)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    // Check if any documents match the query
                    if (!queryDocumentSnapshots.isEmpty()) {
                        // Society already exists, notify the user
                        Log.d("TAG", "Society already exists in Firestore");
                        Toast.makeText(getActivity(), "Society already exists in System", Toast.LENGTH_SHORT).show();

                        binding.showDetailLayout.setVisibility(View.GONE);
                        binding.addDetailLayout.setVisibility(View.VISIBLE);
                    } else {
                        // Society does not exist, add it to Firestore
                        addSocietyToFirestore(society_name, admin_name, security_head_name, city);

                    }
                })
                .addOnFailureListener(e -> Log.e("TAG", "Error checking society existence: " + e.getMessage()));
    }

    // Add the society data to Firestore
    private void addSocietyToFirestore(String society_name, String admin_name, String security_head_name, String city) {
        // Create a new document in the "Society" collection with the provided data
        database.collection("society")
                .add(new Society(society_name, admin_name, security_head_name, city))
                .addOnSuccessListener(documentReference -> {
                    Log.d("TAG", "Society added to Firestore with ID: " + documentReference.getId());
                    // Show a success message to the user
                    Toast.makeText(getActivity(), "Society Details Add to System", Toast.LENGTH_SHORT).show();
                    binding.addDetailLayout.setVisibility(View.GONE);
                    binding.showDetailLayout.setVisibility(View.VISIBLE);

                    FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
                    assert currentUser != null;
                    String uid = currentUser.getUid();
                    database.collection("admin")
                            .document(uid)
                            .update("society_name", society_name)
                            .addOnFailureListener(e -> {
                                // Error writing data to Firestore
                                Toast.makeText(requireContext(), "Failed to add society name in admin document", Toast.LENGTH_SHORT).show();
                            });

                    // Fetch the added data from Firestore
                    fetchSocietyData(society_name);
                })
                .addOnFailureListener(e -> Log.e("TAG", "Error adding society to Firestore: " + e.getMessage()));

    }

    // Fetch the added data from Firestore
    private void fetchSocietyData(String society_name) {
        if (binding == null) {
            Log.e("TAG", "Binding or TextView is null");
            return;
        }
        database.collection("society")
                .whereEqualTo("society_name", society_name)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (QueryDocumentSnapshot documentSnapshot : queryDocumentSnapshots) {
                        if (documentSnapshot.exists()) {
                            // Data exists, display it in the showDetailLayout
                            Society society = documentSnapshot.toObject(Society.class);
                            if (society != null) {
                                // Display the fetched data in TextViews
                                binding.tvSocietyName.setText(society.getsociety_name());
                                binding.tvSocietyHeadName.setText(society.getsociety_head());
                                binding.tvSecurityHeadName.setText(society.getsecurity_head_name());
                                binding.tvSocietyCity.setText(society.getCity());
                            }
                        } else {
                            Log.d("TAG", "No such document");
                        }
                    }
                })
                .addOnFailureListener(e -> Log.e("TAG", "Error fetching society data: " + e.getMessage()));
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Release binding instance when the view hierarchy is destroyed
        binding = null;
    }
}