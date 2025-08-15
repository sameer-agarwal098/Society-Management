package com.example.societymanagementadminpanel;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.os.Bundle;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivityAdmin extends AppCompatActivity {
    BottomNavigationView bottomNavigationView;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_admin);

        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int menuItemId =  item.getItemId();
            if (menuItemId ==  R.id.manage_society) {
                replaceFragment(new ManageSocietyFragment());
                return true;
            }
            else if (menuItemId ==  R.id.nav_visitor) {
                replaceFragment(new AdminVisitorFragment());
                return true;
            }
            else if (menuItemId ==  R.id.notice_board) {
                replaceFragment(new NoticeBoardFragment());
                return true;
            }
            else if (menuItemId ==  R.id.amenities) {
                replaceFragment(new AmenitiesFragment());
                return true;
            }
            else if (menuItemId == R.id.nav_payment_and_service) {
                replaceFragment(new PaymentAndServicesFragment());
                return true;
            }
            return true;
        });
        bottomNavigationView.setSelectedItemId(R.id.manage_society);
    }

    private  void replaceFragment (Fragment fragment){
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(R.id.frame, fragment);
        transaction.commit();
    }
}