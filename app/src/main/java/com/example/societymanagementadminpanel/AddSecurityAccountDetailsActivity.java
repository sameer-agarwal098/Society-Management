package com.example.societymanagementadminpanel;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class AddSecurityAccountDetailsActivity extends AppCompatActivity {
    EditText etName;
    Button btnAddProfileDetail;
    Spinner societySelectorSpinner;
    String name, society;
    Boolean isNameCorrect = false, isSocietyCorrect = false;
    private FirebaseFirestore db;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_security_account_details);

        db = FirebaseFirestore.getInstance();

        etName = findViewById(R.id.et_name);
        societySelectorSpinner = findViewById(R.id.societySelectorSpinner);
        btnAddProfileDetail = findViewById(R.id.btn_addProfileDetail);

        // society selection using spinner
        {
            final List<String> spinnerItems = new ArrayList<>();
            spinnerItems.add("Select your society");
            // Initialize Spinner adapter with the custom layout
            final ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, spinnerItems);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            societySelectorSpinner.setAdapter(adapter);

            db.collection("society").get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String fieldValue = document.getString("society_name");
                            if (fieldValue != null) {
                                spinnerItems.add(fieldValue);
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }

                });
        }

        btnAddProfileDetail.setOnClickListener(view -> {
            String nameInput = etName.getText().toString().trim();
            String societyInput = societySelectorSpinner.getSelectedItem().toString();

            // name validation
            {
                if (TextUtils.isEmpty(nameInput)) {
                    Toast.makeText(getApplicationContext(), "Please enter your full name", Toast.LENGTH_SHORT).show();
                } else if (!isValidFullName(nameInput)) {
                    Toast.makeText(getApplicationContext(), "Please enter a valid full name", Toast.LENGTH_SHORT).show();
                } else {
                    isNameCorrect = true;
                    name = nameInput;
                }
            }

            // society name validation
            {
                int selectedItem = societySelectorSpinner.getSelectedItemPosition();
                if (selectedItem != 0) {
                    isSocietyCorrect = true;
                    society = societyInput;
                } else {
                    Toast.makeText(getApplicationContext(), "Please select your society name", Toast.LENGTH_SHORT).show();
                }
            }

            if (isNameCorrect && isSocietyCorrect){
                AddAccountDetailsToDb(name, society);
            }
        });
    }

    private void AddAccountDetailsToDb(String name, String society) {
        String mobileNo = Objects.requireNonNull(FirebaseAuth.getInstance().getCurrentUser()).getPhoneNumber(); // Get mobile number from Firebase Auth
        // Get current user's UID
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            String uid = currentUser.getUid();
            // Create a new document in the "users" collection with UID as document ID
            Map<String, Object> userData = new HashMap<>();
            userData.put("user_name", name);
//            userData.put("flat_no", flatNo);
//            userData.put("block_no", blockNo);
            userData.put("society_name", society);
            userData.put("mobileNo", mobileNo);

            db.collection("security").document(uid)
                .set(userData)
                .addOnSuccessListener(aVoid -> {
                    // Data successfully written to Firestore
                    Toast.makeText(getApplicationContext(), "Account details added successfully", Toast.LENGTH_SHORT).show();

                    SharedPreferences sharedPreferences = getSharedPreferences("userAccount", MODE_PRIVATE);
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putString("pageAction", "MainActivitySecurity");
                    editor.apply();

                    Intent intent = new Intent(getApplicationContext(), MainActivitySecurity.class);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    // Error writing data to Firestore
                    Toast.makeText(getApplicationContext(), "Failed to add account details", Toast.LENGTH_SHORT).show();
                });
        }
    }

    // validation functions
    private boolean isValidFullName(String fullName) {
        // Split the full name into first name and last name
        String[] parts = fullName.split(" ");
        if (parts.length != 2) {
            // Full name should have two parts: first name and last name
            return false;
        }
        // Check if both parts contain valid characters (alphabets)
        String firstName = parts[0];
        String lastName = parts[1];
        return isAlpha(firstName) && isAlpha(lastName);
    }

    // Method to check if a string contains only alphabetic characters
    private boolean isAlpha(String str) {
        return str.matches("[a-zA-Z]+");
    }

}