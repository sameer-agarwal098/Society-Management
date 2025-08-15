package com.example.societymanagementadminpanel;

import static android.content.ContentValues.TAG;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.FirebaseException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

public class LoginActivity extends AppCompatActivity {
    private LinearLayout mobileNoInputLayout, titleLayout, otpInputLayout;
    private EditText phoneNumberEditText, otpEditText;
    private Spinner countryCodeSpinner;
    //    private TextView timerTextView;
//    private CountDownTimer countDownTimer;
    private String verificationId;
    private Boolean isUserAdmin = false, isUserSecurity = false;
    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // checking user type
        TextView loginMsg = findViewById(R.id.login_msg);
        Intent intent = getIntent();
        String data = intent.getStringExtra("loginAs");
        if (Objects.equals(data, "admin")) {
            isUserAdmin = true;
            loginMsg.setText(R.string.hello_admin_please_login_your_account);
        } else {
            isUserSecurity = true;
            loginMsg.setText(R.string.hello_security);
        }

        SharedPreferences sharedPreferences = getSharedPreferences("userAccount", MODE_PRIVATE);
//        boolean isLoggedIn = sharedPreferences.getBoolean("isLoggedIn", true);
//        String pageAction = sharedPreferences.getString("pageAction", "");
        String loginAction = sharedPreferences.getString("pageAction", "");

        if (loginAction.equals("sendCodePressed")) {
            mobileNoInputLayout.setVisibility(View.GONE);
            titleLayout.setVisibility(View.GONE);
            otpInputLayout.setVisibility(View.VISIBLE);
        }

        firebaseAuth = FirebaseAuth.getInstance();

//        timerTextView = findViewById(R.id.timerTextView);
        mobileNoInputLayout = findViewById(R.id.mobileNoInputLayout);
        titleLayout = findViewById(R.id.title);
        otpInputLayout = findViewById(R.id.otpInputLayout);
        phoneNumberEditText = findViewById(R.id.phoneNumberEditText);
        countryCodeSpinner = findViewById(R.id.countryCodeSpinner);
        otpEditText = findViewById(R.id.otpEditText);
        Button verifyOtpBtn = findViewById(R.id.verifyOtpBtn);
        Button sendCodeBtn = findViewById(R.id.sendCodeBtn);

        // setting country code to spinner
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this, R.array.country_codes, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        countryCodeSpinner.setAdapter(adapter);
        int defaultSelection = adapter.getPosition("+91, INDIA");
        countryCodeSpinner.setSelection(defaultSelection);

        // phone number edittext validation
        sendCodeBtn.setOnClickListener(v -> {
            String phoneNumber = countryCodeSpinner.getSelectedItem().toString().split(", ")[0] + phoneNumberEditText.getText().toString();
            if (!isValidPhoneNumber(phoneNumber)) {
                Toast.makeText(this, "Please enter a valid phone number", Toast.LENGTH_SHORT).show();
            } else {
                sendVerificationCode(phoneNumber);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString("loginAction", "sendCodePressed");
                editor.apply();
                mobileNoInputLayout.setVisibility(View.GONE);
                titleLayout.setVisibility(View.GONE);
                otpInputLayout.setVisibility(View.VISIBLE);
                // Setting timer for otp submission
//                startTimer();
            }
        });

        // otp 6 digit enforce
        otpEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                String otp = s.toString();
                if (otp.length() != 6) {
                    otpEditText.setError("OTP must be 6 digit");
                    verifyOtpBtn.setEnabled(false);
                } else {
                    verifyOtpBtn.setEnabled(true);
                }
            }
        });

        verifyOtpBtn.setOnClickListener(view -> {
            if (TextUtils.isEmpty(otpEditText.getText().toString())) {
                Toast.makeText(LoginActivity.this, "Please enter OTP", Toast.LENGTH_SHORT).show();
            } else {
                verifyCode(otpEditText.getText().toString());
            }
        });

    }

    private void signInWithCredential(PhoneAuthCredential credential) {
        // inside this method we are checking if the code entered is correct or not.
        firebaseAuth.signInWithCredential(credential)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // if the code is correct and the task is successful we are sending our user to new activity.
                        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

                        SharedPreferences sharedPreferences = getSharedPreferences("userAccount", MODE_PRIVATE);
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putBoolean("isLoggedIn", true);
                        assert currentUser != null;
                        editor.putString("mobileNumber", currentUser.getPhoneNumber());

                        FirebaseFirestore db = FirebaseFirestore.getInstance();
                        String colName = null;
                        if (isUserAdmin) {
                            colName = "admin";
                        } else if (isUserSecurity) {
                            colName = "security";
                        }
                        assert colName != null;
                        DocumentReference userRef = db.collection(colName).document(currentUser.getUid());
                        userRef.get().addOnSuccessListener(documentSnapshot -> {
                            if (documentSnapshot.exists()) {
                                if (isUserAdmin) {
                                    editor.putString("pageAction", "MainActivityAdmin");
                                    editor.apply();
                                    Intent i = new Intent(LoginActivity.this, MainActivityAdmin.class);
                                    startActivity(i);
                                    finish();
                                } else if (isUserSecurity) {
                                    editor.putString("pageAction", "MainActivitySecurity");
                                    editor.apply();
                                    Intent i = new Intent(LoginActivity.this, MainActivitySecurity.class);
                                    startActivity(i);
                                    finish();
                                }
                            } else {
                                // New user: Prompt the user to enter account details
                                if (isUserAdmin) {
                                    editor.putString("pageAction", "AddAdminAccountDetailsActivity");
                                    editor.apply();
                                    Intent i = new Intent(LoginActivity.this, AddAdminAccountDetailsActivity.class);
                                    startActivity(i);
                                    finish();
                                } else if (isUserSecurity) {
                                    editor.putString("pageAction", "AddSecurityAccountDetailsActivity");
                                    editor.apply();
                                    Intent i = new Intent(LoginActivity.this, AddSecurityAccountDetailsActivity.class);
                                    startActivity(i);
                                    finish();
                                }
                            }
                        }).addOnFailureListener(e -> {
                            // Handle failure to retrieve user data from Firestore
                        });
                    } else {
                        Toast.makeText(LoginActivity.this, Objects.requireNonNull(task.getException()).getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void sendVerificationCode(String phoneNumber) {
        PhoneAuthOptions options =
                PhoneAuthOptions.newBuilder(firebaseAuth)
                        .setPhoneNumber(phoneNumber)            // Phone number to verify
                        .setTimeout(60L, TimeUnit.SECONDS) // Timeout and unit
                        .setActivity(this)                 // Activity (for callback binding)
                        .setCallbacks(mCallBack)           // OnVerificationStateChangedCallbacks
                        .build();
        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    private final PhoneAuthProvider.OnVerificationStateChangedCallbacks
            // initializing our callbacks for on verification callback method.
            mCallBack = new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
        // below method is used when OTP is sent from Firebase
        @Override
        public void onCodeSent(@NonNull String s, @NonNull PhoneAuthProvider.ForceResendingToken forceResendingToken) {
            super.onCodeSent(s, forceResendingToken);
            // when we receive the OTP it contains a unique id which we are storing in our string which we have already created.
            verificationId = s;
        }

        // this method is called when user receive OTP from Firebase.
        @Override
        public void onVerificationCompleted(PhoneAuthCredential phoneAuthCredential) {
            // below line is used for getting OTP code which is sent in phone auth credentials.
            final String code = phoneAuthCredential.getSmsCode();
            // checking if the code is null or not.
            if (code != null) {
                // if the code is not null then we are setting that code to our OTP edittext field.
                otpEditText.setText(code);
                // after setting this code to OTP edittext field we are calling our verify code method.
                verifyCode(code);
            }
        }

        // this method is called when firebase doesn't sends our OTP code due to any error or issue.
        @Override
        public void onVerificationFailed(FirebaseException e) {
            // displaying error message with firebase exception.
            Toast.makeText(LoginActivity.this, e.getMessage(), Toast.LENGTH_LONG).show();
        }
    };

    // below method is use to verify code from Firebase.
    private void verifyCode(String code) {
        try {
            // below line is used for getting credentials from our verification id and code.
            PhoneAuthCredential credential = PhoneAuthProvider.getCredential(verificationId, code);
            // after getting credential we are calling sign in method.
            signInWithCredential(credential);
        } catch (Exception e) {
            Log.e(TAG, "Error verifying OTP", e);
            Toast.makeText(this, "Error verifying OTP", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean isValidPhoneNumber(String phoneNumber) {
        // For demonstration purpose, let's assume a valid phone number has 10 digits
        return phoneNumber != null && phoneNumber.length() >= 10 && phoneNumber.matches("\\+\\d+");
    }

//    private void startTimer() {
//        countDownTimer = new CountDownTimer(60000, 1000) {
//            public void onTick(long millisUntilFinished) {
//                // Update the TextView with the remaining time
//                timerTextView.setText("Seconds remaining: " + millisUntilFinished / 1000);
//            }
//            public void onFinish() {
//                // When the countdown is finished
//                timerTextView.setText("Timer finished");
//            }
//        }.start();
//    }
//    @Override
//    public void onDestroy() {
//        super.onDestroy();
//        // Cancel the countdown timer to prevent memory leaks
//        if (countDownTimer != null) {
//            countDownTimer.cancel();
//        }
//    }

}

