package com.example.societymanagementadminpanel;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;

public class LoginAs extends AppCompatActivity {
    Button loginAsAdmin, loginAsSecurity;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_as);

        loginAsAdmin = findViewById(R.id.login_as_admin);
        loginAsSecurity = findViewById(R.id.login_as_security);

        SharedPreferences sharedPreferences = getSharedPreferences("userAccount", MODE_PRIVATE);
        boolean isLoggedIn = sharedPreferences.getBoolean("isLoggedIn", false);
        String pageAction = sharedPreferences.getString("pageAction", "");
//        String loginAction = sharedPreferences.getString("pageAction", "");

        if (isLoggedIn) {
            switch (pageAction) {
                case "AddAdminAccountDetailsActivity": {
                    Intent intent = new Intent(getApplicationContext(), AddAdminAccountDetailsActivity.class);
                    startActivity(intent);
                    finish();
                    break;
                }
                case "AddSecurityAccountDetailsActivity": {
                    Intent intent = new Intent(getApplicationContext(), AddSecurityAccountDetailsActivity.class);
                    startActivity(intent);
                    finish();
                    break;
                }
                case "MainActivityAdmin": {
                    Intent intent = new Intent(getApplicationContext(), MainActivityAdmin.class);
                    startActivity(intent);
                    finish();
                    break;
                }
                case "MainActivitySecurity": {
                    Intent intent = new Intent(getApplicationContext(), MainActivitySecurity.class);
                    startActivity(intent);
                    finish();
                    break;
                }
            }
        }

        loginAsAdmin.setOnClickListener(v -> {
            Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
            intent.putExtra("loginAs", "admin");
            startActivity(intent);
            finish();
        });

        loginAsSecurity.setOnClickListener(v -> {
            Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
            intent.putExtra("loginAs", "security");
            startActivity(intent);
            finish();
        });
    }
}