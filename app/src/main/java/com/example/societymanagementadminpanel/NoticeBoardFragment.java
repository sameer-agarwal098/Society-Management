package com.example.societymanagementadminpanel;

import static android.content.ContentValues.TAG;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.societymanagementadminpanel.databinding.FragmentNoticeBoardBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class NoticeBoardFragment extends Fragment {
    private FragmentNoticeBoardBinding binding;
    TextView noDataTextView;
    private final FirebaseFirestore database = FirebaseFirestore.getInstance();
    private NoticeAdapter noticeAdapter;
    private final Context context = getContext();



    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentNoticeBoardBinding.inflate(inflater, container, false);
        return binding.getRoot();

    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding.floatingBtnAddNotice.setOnClickListener(view1 -> {
            Intent intent = new Intent(getActivity(), AddNoticeActivity.class);
            startActivity(intent);
        });
        noDataTextView = view.findViewById(R.id.noDataTextView);

        //Get the Current user ID
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        assert currentUser != null;
        String uid = currentUser.getUid();
        //Fetch the data from Firebase Firestore
        fetchDataOfNoticeBoard(uid);

    }

    @SuppressLint("NotifyDataSetChanged")
    private void fetchDataOfNoticeBoard(String uid) {
        database.collection("admin")
                .document(uid)
                .collection("noticeBoard")
                .document("notices")
                .collection("notices")
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Log.e(TAG, "Listen failed: ", error);
                        Toast.makeText(getContext(), "No Notice Found!,Please Check your Internet Connection.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    List<Notice> noticeList = new ArrayList<>();
                    assert value != null;
                    for (QueryDocumentSnapshot document : value) {
                        Notice notice = document.toObject(Notice.class);
                        noticeList.add(notice);
                    }

                    binding.noticeBoard.setLayoutManager(new LinearLayoutManager(context));
                    binding.noticeBoard.setHasFixedSize(false);

                    // Create and set adapter
                    noticeAdapter = new NoticeAdapter(noticeList, notice -> {

                        // Create an Intent to pass the detail of Notice.
                        Intent intent = new Intent(getActivity(), DetailNoticeBoardActivity.class);
                        intent.putExtra("noticeId", notice.getId());
                        intent.putExtra("noticeTitle", notice.getTitle());
                        intent.putExtra("noticeDescription", notice.getDescription());
                        intent.putExtra("noticeDate", notice.getDate());
                        startActivity(intent);

                    });

                    binding.noticeBoard.setAdapter(noticeAdapter);
                    binding.noticeBoard.clearFocus();
                    noticeAdapter.notifyDataSetChanged();
                    if (noticeAdapter.getItemCount() == 0) {
                        noDataTextView.setVisibility(View.VISIBLE);
                    } else {
                        noDataTextView.setVisibility(View.GONE);
                    }
                });

    }

}