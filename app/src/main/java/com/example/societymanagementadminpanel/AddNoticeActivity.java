package com.example.societymanagementadminpanel;

import static android.content.ContentValues.TAG;

import static com.google.firebase.messaging.Constants.MessagePayloadKeys.SENDER_ID;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.societymanagementadminpanel.databinding.ActivityAddNoticeBinding;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.RemoteMessage;

import org.json.JSONObject;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class AddNoticeActivity extends AppCompatActivity {
    private ActivityAddNoticeBinding binding;
    private final FirebaseFirestore database = FirebaseFirestore.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddNoticeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        //Get the Current user ID
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        assert currentUser != null;
        String uid = currentUser.getUid();

        //Make the Date EditText Un-Editable
        binding.noticeDate.setEnabled(false);
        binding.noticeDate.setText(getCurrentDate());

        //Call the function for add notice detail into firestore
        binding.btnAddNotice.setOnClickListener(view -> addNotice(uid));
    }

    private void addNotice(String uid) {
        String title = Objects.requireNonNull(binding.noticeTitle.getText()).toString().trim();
        String description = Objects.requireNonNull(binding.noticeDescription.getText()).toString().trim();
        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(description)) {
            Toast.makeText(this, "Please fill in all the fields", Toast.LENGTH_SHORT).show();
        } else {
            // Generate a unique ID for the notice
            String noticeID = database.collection("admin").document(uid).collection("noticeBoard").document("notices").collection("notices").document().getId();
            Map<String, Object> notice = new HashMap<>();
            notice.put("id", noticeID);
            notice.put("title", title);
            notice.put("description", description);
            notice.put("date", getCurrentDate());

            // Add notice to Firestore
            database.collection("admin").document(uid).collection("noticeBoard").document("notices").collection("notices").document(noticeID).set(notice)
                    .addOnSuccessListener(aVoid -> {
                        // sending user notification
                        database.collection("admin").document(uid).addSnapshotListener((value, error) -> {
                            if (error != null) {
                                Log.e("TAG", "Error getting society documents: ", error);
                                return;
                            }
                            if (value != null && value.exists()) {
                                String society_name = value.getString("society_name");
                                database.collection("user_notification_tokens").get()
                                    .addOnCompleteListener(task -> {
                                        if (task.isSuccessful()) {
                                            for (QueryDocumentSnapshot document : task.getResult()) {
                                                String userSocietyName = document.getString("society_name");
                                                assert userSocietyName != null;
                                                if (userSocietyName.equals(society_name)) {
                                                    String userToken = document.getString("token");
                                                    sendNotificationToUser(userToken);
                                                }
                                            }
                                        } else {
                                            Log.e(TAG, "Error getting documents: ", task.getException());
                                        }
                                    });
                            } else {
                                Log.d("TAG", "No such document");
                            }
                        });

                        Toast.makeText(AddNoticeActivity.this, "Add Notice Detail Successfully", Toast.LENGTH_SHORT).show();
                        binding.noticeTitle.setText("");
                        binding.noticeDescription.setText("");
                        finish();
                    })
                    .addOnFailureListener(e -> Toast.makeText(AddNoticeActivity.this, "Failed to Add Notice Detail", Toast.LENGTH_SHORT).show());
        }
    }
    private void sendNotificationToUser(String token) {
        try {
            JSONObject jsonObject = new JSONObject();

            JSONObject notificationPayload = new JSONObject();
            notificationPayload.put("title", "New Notice Added");
            notificationPayload.put("body", "Check out the latest notice from the admin.");

            JSONObject dataObj = new JSONObject();
            dataObj.put("society_name", "abc");

            jsonObject.put("notification", notificationPayload);
            jsonObject.put("date", dataObj);
            jsonObject.put("to", token);
            callApi(jsonObject);
        }catch (Exception e){
            Log.d(TAG, "sendNotificationToUser: " + e);
        };
    }
    private void callApi(JSONObject jsonObject){
        MediaType JSON = MediaType.get("application/json");
        OkHttpClient client = new OkHttpClient();
        String url = "https://fcm.googleapis.com/fcm/send";
        RequestBody body = RequestBody.create(jsonObject.toString(), JSON);
        Request request = new Request.Builder().
            url(url).
            post(body).
            header("Authorization", "Bearer AAAAlNOsY24:APA91bE6-wVT2Pdtn3_B6eU8h8rHRinIlWGvLa_35Z4lyAflzq6FsATZ8TVv6EmnleteRkQ0Dtnl4VJtmeByXWpSnnMQyRk4M6qNpCcxv-Bg56KZs7lQdwe2NyVtjO7agpAI2KMaS9_r")
            .build();
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                Log.d(TAG, "onFailure: " + e);
            }
            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {}
        });
    }

    private String getCurrentDate() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
        return dateFormat.format(new Date());
    }
}