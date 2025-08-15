package com.example.societymanagementadminpanel;

import static android.content.ContentValues.TAG;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.societymanagementadminpanel.databinding.ActivityDetailVisitorBinding;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class DetailVisitorActivity extends AppCompatActivity {
    private ActivityDetailVisitorBinding binding;
    private final FirebaseFirestore database = FirebaseFirestore.getInstance();
//    Intent intent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDetailVisitorBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setDetailOnView();
        binding.updateVisitorDetail.setOnClickListener(view -> openUpdateDialog());
    }

    private void openUpdateDialog() {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(this);
        View alertDialogView = getLayoutInflater().inflate(R.layout.update_visitor_layout, null);
        alertDialog.setView(alertDialogView);
        Button update = alertDialogView.findViewById(R.id.btn_update_visitor_detail);
        Button close = alertDialogView.findViewById(R.id.btn_close);
        Spinner status = alertDialogView.findViewById(R.id.update_status_Spinner);
        final List<String> spinnerItems = new ArrayList<>();
        spinnerItems.add("Inside");
        spinnerItems.add("Outside");
        // Initialize Spinner adapter with the custom layout
        final ArrayAdapter<String> adapter = new ArrayAdapter<>(DetailVisitorActivity.this, android.R.layout.simple_list_item_1, spinnerItems);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        status.setAdapter(adapter);
        Intent intent = getIntent();
        database.collection("visitors")
                .document(Objects.requireNonNull(intent.getStringExtra("visitor_id"))).addSnapshotListener((documentSnapshot, error) -> {
                    if (documentSnapshot != null && documentSnapshot.exists()) {
                        status.setSelection(spinnerItems.indexOf(documentSnapshot.getString("visitor_status")));
                    } else {
                        Toast.makeText(DetailVisitorActivity.this, "Failed to Fetch Data of Visitor", Toast.LENGTH_SHORT).show();
                    }
                });
        alertDialog.setTitle("Update Visitor Status");
        AlertDialog dialog = alertDialog.create();
        dialog.show();

        update.setOnClickListener(view -> {
            updateVisitorStatus(status.getSelectedItem().toString());
            dialog.dismiss();
        });
        close.setOnClickListener(view -> dialog.dismiss());

    }

    private void updateVisitorStatus(String status) {
        Intent intent = getIntent();
        String id = intent.getStringExtra("visitor_id");
        assert id != null;
        DocumentReference docRef = database.collection("visitors")
                .document(id);
        Map<String, Object> data = new HashMap<>();
        data.put("visitor_status", status);
        docRef.update(data).addOnSuccessListener(
                update -> {
                    Toast.makeText(DetailVisitorActivity.this, "Visitor Status Successfully", Toast.LENGTH_SHORT).show();
                    setDetailOnView();
                }
        ).addOnFailureListener(e -> {
            Log.w(TAG, "Error updating document", e);
            Toast.makeText(DetailVisitorActivity.this, "Error During Updating Visitor Status: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void setDetailOnView() {
        Intent intent = getIntent();
        String visitorId = intent.getStringExtra("visitor_id");
        assert visitorId != null;
        database.collection("visitors")
                .document(visitorId).addSnapshotListener((documentSnapshot, error) -> {
                    if (error != null) {
                        Toast.makeText(DetailVisitorActivity.this, "Error fetching data: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (documentSnapshot != null && documentSnapshot.exists()) {
                        // Update UI with the retrieved data
                        binding.societyName.setText(documentSnapshot.getString("society_name"));
                        binding.visitorName.setText(documentSnapshot.getString("visitor_name"));
                        binding.visitorMobileNo.setText(documentSnapshot.getString("visitor_mobile_no"));
                        binding.blockNoToVisit.setText(documentSnapshot.getString("block_no_to_visit"));
                        binding.flatNoToVisit.setText(documentSnapshot.getString("flat_no_to_visit"));
                        binding.visitDateAndTime.setText(documentSnapshot.getString("visit_date_and_time"));
                        binding.visitorStatus.setText(documentSnapshot.getString("visitor_status"));
                    } else {
                        Toast.makeText(DetailVisitorActivity.this, "Failed to Fetch Data of Visitor", Toast.LENGTH_SHORT).show();
                    }
                });

    }
}