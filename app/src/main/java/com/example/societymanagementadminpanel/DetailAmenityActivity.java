package com.example.societymanagementadminpanel;

import static android.content.ContentValues.TAG;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.societymanagementadminpanel.databinding.ActivityDetailAmenityBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class DetailAmenityActivity extends AppCompatActivity {
    private ActivityDetailAmenityBinding binding;
    private final FirebaseFirestore database = FirebaseFirestore.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDetailAmenityBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        //Show the Detail on View
        setDetailOnView();

        //Click Event for Delete Amenity Button
        binding.btnDeleteAmenity.setOnClickListener(view -> getSocietyInfo());

        //Click Event for Update Amenity Button
        binding.btnUpdateAmenity.setOnClickListener(view -> openUpdateDialog());

    }

    private void openUpdateDialog() {
        AlertDialog.Builder updateDialog = new AlertDialog.Builder(this);
        View updateDialogView = getLayoutInflater().inflate(R.layout.update_amenity_layout, null);
        updateDialog.setView(updateDialogView);

        EditText updateName = updateDialogView.findViewById(R.id.amenity_name);
        EditText updateState = updateDialogView.findViewById(R.id.amenity_state);
        EditText updatePrice = updateDialogView.findViewById(R.id.amenity_price);
        Intent intent = getIntent();

        {
            FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
            assert currentUser != null;
            String uid = currentUser.getUid();

            database.collection("admin").document(uid).get().addOnSuccessListener(documentSnapshot -> {
                String societyName = documentSnapshot.getString("society_name");
                if (TextUtils.isEmpty(societyName)) {
                    Log.e("Tag", "Society Name is empty");
                } else {
                    // Query the "society" collection to find the document with matching society_name
                    database.collection("society").whereEqualTo("society_name", societyName).get().addOnSuccessListener(querySnapshot -> {
                        if (!querySnapshot.isEmpty()) {
                            // Get the first document (assuming there's only one)
                            DocumentSnapshot societyDoc = querySnapshot.getDocuments().get(0);
                            String societyId = societyDoc.getId();
                            String amenityId = intent.getStringExtra("amenityID");
                            assert amenityId != null;
                            DocumentReference docRef = database.collection("society").document(societyId).collection("amenities").document("amenity").collection("amenity").document(amenityId);
                            docRef.get().addOnSuccessListener(documentSnapshot1 -> {
                                        if (documentSnapshot1.exists()) {
                                            updateName.setText(documentSnapshot1.getString("amenityName"));
                                            updatePrice.setText(documentSnapshot1.getString("amenityPrice"));
                                            updateState.setText(documentSnapshot1.getString("amenityState"));
                                        }
                                    }
                            );
                        }
                    });
                }
            });

        }
        updateDialog.setTitle("Update Amenity");
        AlertDialog alertDialog = updateDialog.create();
        alertDialog.show();

        Button updateDialogBtn = updateDialogView.findViewById(R.id.btn_update_amenity);
        Button closeDialogBtn = updateDialogView.findViewById(R.id.btn_close_amenity);

        updateDialogBtn.setOnClickListener(view -> {
            if (updateName.getText().toString().trim().isEmpty() || updatePrice.getText().toString().trim().isEmpty() || updateState.getText().toString().trim().isEmpty()) {
                Toast.makeText(DetailAmenityActivity.this, "Please fill detail in all fields", Toast.LENGTH_SHORT).show();
            } else {
                //Get the Current user ID
                FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
                assert currentUser != null;
                String uid = currentUser.getUid();

                database.collection("admin").document(uid).get().addOnSuccessListener(documentSnapshot -> {
                    String societyName = documentSnapshot.getString("society_name");
                    if (TextUtils.isEmpty(societyName)) {
                        Log.e("Tag", "Society Name is empty");
                    } else {
                        // Query the "society" collection to find the document with matching society_name
                        database.collection("society").whereEqualTo("society_name", societyName).get().addOnSuccessListener(querySnapshot -> {
                            if (!querySnapshot.isEmpty()) {
                                // Get the first document (assuming there's only one)
                                DocumentSnapshot societyDoc = querySnapshot.getDocuments().get(0);
                                String societyId = societyDoc.getId();
                                // Society ID found, you can use it
                                Log.w("Tag", "Society ID: " + societyId);
                                updateAmenity(updateName.getText().toString(), updatePrice.getText().toString(), updateState.getText().toString(), societyId);
                                alertDialog.dismiss();
                                setDetailOnView();
                            }
                        });
                    }
                }).addOnFailureListener(e -> Log.e("Tag", "Admin ID Not Found"));


            }
        });

        closeDialogBtn.setOnClickListener(view -> alertDialog.dismiss());

    }

    private void updateAmenity(String name, String price, String state, String societyId) {

        Intent intent = getIntent();
        String amenityID = intent.getStringExtra("amenityID");
        Log.w("Tag", "Amenity Id:" + amenityID);
        assert amenityID != null;
        DocumentReference docRef = database.collection("society")
                .document(societyId)
                .collection("amenities")
                .document("amenity")
                .collection("amenity")
                .document(amenityID);

        Map<String, Object> data = new HashMap<>();
        data.put("amenityName", name);
        data.put("amenityPrice", price);
        data.put("amenityState", state);

        docRef.update(data)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Document updated successfully!");
                    Toast.makeText(DetailAmenityActivity.this, "Document updated successfully!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Error updating document", e);
                    Toast.makeText(DetailAmenityActivity.this, "Error During Updating Notice: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void getSocietyInfo() {
        //Get the Current user ID
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        assert currentUser != null;
        String uid = currentUser.getUid();

        database.collection("admin").document(uid).get().addOnSuccessListener(documentSnapshot -> {
            String societyName = documentSnapshot.getString("society_name");
            if (TextUtils.isEmpty(societyName)) {
                Log.e("Tag", "Society Name is empty");
            } else {
                // Query the "society" collection to find the document with matching society_name
                database.collection("society").whereEqualTo("society_name", societyName).get().addOnSuccessListener(querySnapshot -> {
                    if (!querySnapshot.isEmpty()) {
                        // Get the first document (assuming there's only one)
                        DocumentSnapshot societyDoc = querySnapshot.getDocuments().get(0);
                        String societyId = societyDoc.getId();
                        // Society ID found, you can use it
                        Log.w("Tag", "Society ID: " + societyId);
                        deleteAmenity(societyId);
                    }
                });
            }
        }).addOnFailureListener(e -> Log.e("Tag", "Admin ID Not Found"));
    }

    private void deleteAmenity(String societyId) {

        Intent intent = getIntent();
        String amenityId = intent.getStringExtra("amenityID");

        // Access the amenity document in the amenities sub-collection of the society
        assert amenityId != null;
        database.collection("society").document(societyId).collection("amenities").document("amenity").collection("amenity").document(amenityId).delete().addOnSuccessListener(aVoid -> {
            Toast.makeText(DetailAmenityActivity.this, "Amenity deleted successfully", Toast.LENGTH_SHORT).show();
            finish();
            // Optionally perform any other actions after successful deletion
        }).addOnFailureListener(e -> Toast.makeText(DetailAmenityActivity.this, "Failed to delete amenity: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void setDetailOnView() {
        //Get the Current user ID
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        assert currentUser != null;
        String uid = currentUser.getUid();

        database.collection("admin").document(uid).get().addOnSuccessListener(documentSnapshot -> {
            String societyName = documentSnapshot.getString("society_name");
            if (TextUtils.isEmpty(societyName)) {
                Log.e("Tag", "Society Name is empty");
            } else {
                // Query the "society" collection to find the document with matching society_name
                database.collection("society").whereEqualTo("society_name", societyName).get().addOnSuccessListener(querySnapshot -> {
                    if (!querySnapshot.isEmpty()) {
                        // Get the first document (assuming there's only one)
                        DocumentSnapshot societyDoc = querySnapshot.getDocuments().get(0);
                        String societyId = societyDoc.getId();
                        Intent intent = getIntent();
                        String amenityId = intent.getStringExtra("amenityID");
                        assert amenityId != null;
                        DocumentReference docRef = database.collection("society").document(societyId).collection("amenities").document("amenity").collection("amenity").document(amenityId);
                        docRef.get().addOnSuccessListener(documentSnapshot1 -> {
                                    if (documentSnapshot1.exists()) {
                                        binding.tvAmenityName.setText(documentSnapshot1.getString("amenityName"));
                                        binding.tvAmenityPrice.setText(documentSnapshot1.getString("amenityPrice"));
                                        binding.tvAmenityState.setText(documentSnapshot1.getString("amenityState"));
                                    }
                                }
                        );
                    }
                });
            }
        });

    }
}