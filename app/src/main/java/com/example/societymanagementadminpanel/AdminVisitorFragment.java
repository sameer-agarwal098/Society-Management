package com.example.societymanagementadminpanel;

import static android.content.ContentValues.TAG;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.societymanagementadminpanel.databinding.FragmentAdminVisitorBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class AdminVisitorFragment extends Fragment {
    private FragmentAdminVisitorBinding binding;
    private final FirebaseFirestore database = FirebaseFirestore.getInstance();
    private AdminVisitorAdapter adminVisitorAdapter;
    private List<AdminVisitor> visitorList;
    private final Context context=getContext();

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment using View Binding
        binding = FragmentAdminVisitorBinding.inflate(inflater, container, false);
        visitorList=new ArrayList<>();
        adminVisitorAdapter=new AdminVisitorAdapter(visitorList,context);
        binding.adminVisitorRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.adminVisitorRecyclerView.setAdapter(adminVisitorAdapter);

        fetchDataFromDatabase();

        return binding.getRoot();
    }

    @SuppressLint("NotifyDataSetChanged")
    private void fetchDataFromDatabase() {
        String currentUserId = Objects.requireNonNull(FirebaseAuth.getInstance().getCurrentUser()).getUid();
        database.collection("admin").document(currentUserId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        if (documentSnapshot.contains("society_name")) {
                            String societyName = documentSnapshot.getString("society_name");
                            database.collection("visitors")
                                    .whereEqualTo("society_name", societyName)
                                    .addSnapshotListener((queryDocumentSnapshots, error) -> {
                                        if (error != null) {
                                            Log.e(TAG, "Listen failed: ", error);
                                            Toast.makeText(requireContext(), "Failed to fetch visitors", Toast.LENGTH_SHORT).show();
                                            return;
                                        }
                                        if (queryDocumentSnapshots != null) {
                                            visitorList.clear();
                                            for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                                                String visitorName = document.getString("visitor_name");
                                                String visitDateAndTime = document.getString("visit_date_and_time");
                                                AdminVisitor visitor=new AdminVisitor(visitorName,visitDateAndTime);
                                                visitorList.add(visitor);
                                            }
                                            adminVisitorAdapter.notifyDataSetChanged();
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