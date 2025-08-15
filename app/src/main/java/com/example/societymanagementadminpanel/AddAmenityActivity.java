package com.example.societymanagementadminpanel;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.societymanagementadminpanel.databinding.ActivityAddAmenityBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class AddAmenityActivity extends AppCompatActivity {
    private ActivityAddAmenityBinding binding;
    private final FirebaseFirestore database = FirebaseFirestore.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddAmenityBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        //Get the Current user ID
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        assert currentUser != null;
        String uid = currentUser.getUid();

        binding.btnAddAmenity.setOnClickListener(view -> getAdminSocietyName(uid));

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
                            Log.w("Tag", "Society Name:" + societyName);
                            if (Objects.equals(societyName, "")) {
                                Log.e("Tag", "Does not found any Society Name ");

                            } else {
                                addAmenity(societyName);
                            }

                        } else {
                            Log.e("Tag", "Does not found any Society Field ");
                        }
                    }
                }).addOnFailureListener(e -> Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show());

    }

    private void addAmenity(String society_name) {
        // Retrieve data from input fields
        String name = Objects.requireNonNull(binding.amenityName.getText()).toString().trim();
        String state = Objects.requireNonNull(binding.amenityState.getText()).toString().trim();
        String price = Objects.requireNonNull(binding.amenityPrice.getText()).toString().trim();

        //Check the input field is null or not\
        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(state) || TextUtils.isEmpty(price)) {
            Toast.makeText(this, "Please fill in all the fields", Toast.LENGTH_SHORT).show();
        } else {
            // All fields are filled, proceed to save data to Firestore

            // Query society collection for documents with matching society_name
            database.collection("society")
                    .whereEqualTo("society_name", society_name)
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        // Check if any matching documents are found
                        if (!queryDocumentSnapshots.isEmpty()) {
                            // Get the first document (assuming there's only one)
                            DocumentSnapshot societyDoc = queryDocumentSnapshots.getDocuments().get(0);

                            // Generate a unique ID for the amenity
                            String amenityID = database.collection("society")
                                    .document(societyDoc.getId())
                                    .collection("amenities")
                                    .document("amenity")
                                    .collection("amenity")
                                    .document().getId();

                            // Create a new notice object
                            Map<String, Object> amenity = new HashMap<>();
                            amenity.put("amenityID", amenityID);
                            amenity.put("amenityName", name);
                            amenity.put("amenityPrice", price);
                            amenity.put("amenityState", state);

                            // Add the amenity document to the amenities sub-collection of the society
                            database.collection("society")
                                    .document(societyDoc.getId())
                                    .collection("amenities")
                                    .document("amenity")
                                    .collection("amenity")
                                    .document(amenityID)
                                    .set(amenity)
                                    .addOnSuccessListener(documentReference -> {
                                        Toast.makeText(AddAmenityActivity.this, "Amenity added successfully", Toast.LENGTH_SHORT).show();
                                        // Clear input fields after successful addition
                                        binding.amenityName.setText("");
                                        binding.amenityPrice.setText("");
                                        binding.amenityState.setText("");
                                        finish();
                                    })
                                    .addOnFailureListener(e -> Toast.makeText(AddAmenityActivity.this, "Failed to Add Amenity ", Toast.LENGTH_SHORT).show());
                        } else {
                            Toast.makeText(AddAmenityActivity.this, "No society found with the specified name", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e -> Toast.makeText(AddAmenityActivity.this, "Failed to query society: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        }
    }
}