package com.example.societymanagementadminpanel;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class AddAdminAccountDetailsActivity extends AppCompatActivity {
    EditText etName;
    Button btnAddProfileDetail;
    String name;
    Boolean isNameCorrect = false;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_admin_account_details);

        db = FirebaseFirestore.getInstance();

        etName = findViewById(R.id.et_name);
        btnAddProfileDetail = findViewById(R.id.btn_addProfileDetail);

        btnAddProfileDetail.setOnClickListener(view -> {
            String nameInput = etName.getText().toString().trim();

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

            if (isNameCorrect) {
                AddAccountDetailsToDb(name);
            }
        });
    }

    private void AddAccountDetailsToDb(String name) {
        String mobileNo = Objects.requireNonNull(FirebaseAuth.getInstance().getCurrentUser()).getPhoneNumber(); // Get mobile number from Firebase Auth
        // Get current user's UID
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            String uid = currentUser.getUid();
            // Create a new document in the "users" collection with UID as document ID
            Map<String, Object> userData = new HashMap<>();
            userData.put("user_name", name);
            userData.put("flat_no", "");
            userData.put("block_no", "");
            userData.put("society_name", "");
            userData.put("mobileNo", mobileNo);

            db.collection("admin").document(uid)
                    .set(userData)
                    .addOnSuccessListener(aVoid -> {
                        // Data successfully written to Firestore
                        Toast.makeText(getApplicationContext(), "Account details added successfully", Toast.LENGTH_SHORT).show();

                        SharedPreferences sharedPreferences = getSharedPreferences("userAccount", MODE_PRIVATE);
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putString("pageAction", "MainActivityAdmin");
                        editor.apply();

                        Intent intent = new Intent(getApplicationContext(), MainActivityAdmin.class);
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