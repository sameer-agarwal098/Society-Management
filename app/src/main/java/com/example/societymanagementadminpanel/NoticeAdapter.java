package com.example.societymanagementadminpanel;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class NoticeAdapter extends RecyclerView.Adapter<NoticeAdapter.NoticeViewHolder> {
    private final List<Notice> noticeList;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Notice notice);
    }

    public NoticeAdapter(List<Notice> noticeList, OnItemClickListener listener) {
        this.noticeList = noticeList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public NoticeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.noticeboard_item, parent, false);
        return new NoticeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoticeViewHolder holder, int position) {
        Notice notice = noticeList.get(position);
        holder.bind(notice, listener);
    }

    @Override
    public int getItemCount() {
        return noticeList.size();
    }

    public static class NoticeViewHolder extends RecyclerView.ViewHolder {
        private final TextView titleTextView;
        private final TextView dateTextView;

        public NoticeViewHolder(@NonNull View itemView) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.notice_title);
            dateTextView = itemView.findViewById(R.id.notice_date);
        }

        public void bind(final Notice notice, final OnItemClickListener listener) {
            titleTextView.setText(notice.getTitle());
            dateTextView.setText(notice.getDate());

            itemView.setOnClickListener(v -> listener.onItemClick(notice));
        }
    }
}
