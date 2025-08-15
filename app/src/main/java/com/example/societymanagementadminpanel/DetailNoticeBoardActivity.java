package com.example.societymanagementadminpanel;

import static android.content.ContentValues.TAG;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.societymanagementadminpanel.databinding.ActivityDetailNoticeBoardBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class DetailNoticeBoardActivity extends AppCompatActivity {
    private ActivityDetailNoticeBoardBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //View binding for DetailNoticeBoard
        binding = ActivityDetailNoticeBoardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        //Show the Detail on View
        setDetailOnView();

        //Click Event for Update Notice Button
        binding.btnUpdateNotice.setOnClickListener(view -> {
            Intent intent = getIntent();
            String noticeId = intent.getStringExtra("noticeId");
            openUpdateDialog(noticeId);

        });

        //Click Event for Delete Notice Button
        binding.btnDeleteNotice.setOnClickListener(view -> {
            Intent intent = getIntent();
            String noticeId = intent.getStringExtra("noticeId");
            deleteNotice(noticeId);
        });

    }

    private void setDetailOnView() {
        Intent intent = getIntent();
        binding.tvNoticeTitle.setText(intent.getStringExtra("noticeTitle"));
        binding.tvNoticeDate.setText(intent.getStringExtra("noticeDate"));
        binding.tvNoticeDescription.setText(intent.getStringExtra("noticeDescription"));
    }

    private void openUpdateDialog(String noticeId) {
        AlertDialog.Builder updateDialog = new AlertDialog.Builder(this);
        LayoutInflater layoutInflater = getLayoutInflater();
        View updateDialogView = layoutInflater.inflate(R.layout.update_notice_layout, null);
        updateDialog.setView(updateDialogView);

        EditText updateTitle = updateDialogView.findViewById(R.id.update_notice_title);
        EditText updateDescription = updateDialogView.findViewById(R.id.update_notice_description);
        EditText updateDate = updateDialogView.findViewById(R.id.update_notice_date);

        // Fetch the current notice data from Firestore
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        assert currentUser != null;
        String uid = currentUser.getUid();

        DocumentReference docRef = db.collection("admin")
                .document(uid)
                .collection("noticeBoard")
                .document("notices")
                .collection("notices")
                .document(noticeId);

        docRef.get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String title = documentSnapshot.getString("title");
                        String description = documentSnapshot.getString("description");

                        updateTitle.setText(title);
                        updateDescription.setText(description);
                        updateDate.setText(getCurrentDate());
                    }
                }).addOnFailureListener(e -> {
                    Log.e(TAG, "Error fetching document: ", e);
                    Toast.makeText(DetailNoticeBoardActivity.this, "Error fetching notice data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });

        updateDate.setEnabled(false);

        updateDialog.setTitle("Update Notice");
        AlertDialog alertDialog = updateDialog.create();
        alertDialog.show();

        Button updateDialogBtn = updateDialogView.findViewById(R.id.btn_update_notice);
        Button closeDialogBtn = updateDialogView.findViewById(R.id.btn_close_notice);
        updateDialogBtn.setOnClickListener(view -> {
            String updatedTitle = updateTitle.getText().toString().trim();
            String updatedDescription = updateDescription.getText().toString().trim();
            String updatedDate = updateDate.getText().toString().trim();

            if (updatedTitle.isEmpty() || updatedDescription.isEmpty() || updatedDate.isEmpty()) {
                // Display appropriate message if any of the fields are empty
                Toast.makeText(DetailNoticeBoardActivity.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            } else {
                // Proceed with updating notice data if all fields are filled
                updateNoticeData(noticeId, updatedTitle, updatedDescription, updatedDate);
                Toast.makeText(DetailNoticeBoardActivity.this, "Notice Data Updated", Toast.LENGTH_SHORT).show();
                alertDialog.dismiss();
            }
        });
        closeDialogBtn.setOnClickListener(view -> alertDialog.dismiss());

    }

    private void updateNoticeData(String noticeId, String updatedTitle, String updatedDescription, String updatedDate) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        assert currentUser != null;
        String uid = currentUser.getUid();
        DocumentReference docRef = db.collection("admin")
                .document(uid)
                .collection("noticeBoard")
                .document("notices")
                .collection("notices")
                .document(noticeId);

        Map<String, Object> data = new HashMap<>();
        data.put("title", updatedTitle);
        data.put("description", updatedDescription);
        data.put("date", updatedDate);

        docRef.update(data)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Document updated successfully!");
                    // You may refresh the UI if needed
                    binding.tvNoticeTitle.setText(updatedTitle);
                    binding.tvNoticeDescription.setText(updatedDescription);
                    binding.tvNoticeDate.setText(updatedDate);

                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Error updating document", e);
                    Toast.makeText(DetailNoticeBoardActivity.this, "Error During Updating Notice: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void deleteNotice(String noticeId) {
        // Get a reference to the Firestore collection
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Get the current user ID
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        assert currentUser != null;
        String uid = currentUser.getUid();

        // Get a reference to the document to be deleted
        DocumentReference docRef = db.collection("admin")
                .document(uid)
                .collection("noticeBoard")
                .document("notices")
                .collection("notices")
                .document(noticeId);

        // Delete the document
        docRef.delete().addOnSuccessListener(aVoid -> {
                    Toast.makeText(DetailNoticeBoardActivity.this, "Notice deleted successfully", Toast.LENGTH_SHORT).show();
                    finish(); // Close the activity after successful deletion
                })
                .addOnFailureListener(e -> Toast.makeText(DetailNoticeBoardActivity.this, "Error deleting notice: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private String getCurrentDate() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
        return dateFormat.format(new Date());
    }

}