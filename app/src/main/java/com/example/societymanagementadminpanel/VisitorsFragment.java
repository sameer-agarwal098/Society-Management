package com.example.societymanagementadminpanel;

import static android.content.ContentValues.TAG;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class VisitorsFragment extends Fragment {
    private RecyclerView recyclerView;
    TextView noDataTextView;
    private VisitorAdapter adapter;
    private List<Visitor> visitorList;
    private final FirebaseFirestore database = FirebaseFirestore.getInstance();
//    private final Context context = getContext();

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_visitors, container, false);
        noDataTextView = view.findViewById(R.id.noDataTextViewVisitors);
        recyclerView = view.findViewById(R.id.visitorRecyclerView);
        visitorList = new ArrayList<>();

        String uid = Objects.requireNonNull(FirebaseAuth.getInstance().getCurrentUser()).getUid();
        database.collection("security").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        if (documentSnapshot.contains("society_name")) {
                            String societyName = documentSnapshot.getString("society_name");
                            Log.d("VisitorsFragment", "Fetching data of visitors...");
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
                                                String visitor_id, society_name, visitor_name, visitor_mobile_no, block_no_to_visit, flat_no_to_visit, visit_date_and_time, visitor_status;
                                                visitor_id = document.getString("visitor_id");
                                                society_name = document.getString("society_name");
                                                visitor_name = document.getString("visitor_name");
                                                visitor_mobile_no = document.getString("visitor_mobile_no");
                                                block_no_to_visit = document.getString("block_no_to_visit");
                                                flat_no_to_visit = document.getString("flat_no_to_visit");
                                                visit_date_and_time = document.getString("visit_date_and_time");
                                                visitor_status = document.getString("visitor_status");
                                                Visitor visitor = new Visitor(visitor_id, society_name, visitor_name, visitor_mobile_no, block_no_to_visit, flat_no_to_visit, visit_date_and_time, visitor_status);
                                                visitorList.add(visitor);
                                            }
                                            if (visitorList.isEmpty()) {
                                                noDataTextView.setVisibility(View.VISIBLE);
                                            } else {
                                                noDataTextView.setVisibility(View.GONE);
                                            }
                                            if (isAdded() && getContext() != null) {
                                                recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
                                                adapter = new VisitorAdapter(visitorList, requireContext());
                                                recyclerView.setAdapter(adapter);
                                                Log.d(TAG, "fetchVisitorData: " + adapter.getItemCount());
                                                adapter.notifyDataSetChanged();
                                            }
                                        }
                                    });
                        } else {
                            Log.e("VisitorsFragment", "Society name not found in security document");
                        }
                    } else {
                        Log.e("VisitorsFragment", "Security document does not exist");
                    }
                });
        return view;
    }

}