package com.example.reelcitydemo1010.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reelcitydemo1010.R;
import com.example.reelcitydemo1010.model.Badge;

import java.util.ArrayList;
import java.util.List;

public class BadgeAdapter extends RecyclerView.Adapter<BadgeAdapter.BadgeViewHolder> {

    private List<Badge> badges = new ArrayList<>();

    public void submitList(List<Badge> newBadges) {
        if (newBadges == null) {
            this.badges = new ArrayList<>();
        } else {
            this.badges = newBadges;
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BadgeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_badge, parent, false);
        return new BadgeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BadgeViewHolder holder, int position) {
        Badge badge = badges.get(position);
        holder.tvEmoji.setText(badge.getEmoji());
        holder.tvTitle.setText(badge.getTitle());
        holder.tvDesc.setText(badge.getDescription());
        holder.itemView.setAlpha(badge.isUnlocked() ? 1f : 0.4f);
    }

    @Override
    public int getItemCount() {
        return badges.size();
    }

    static class BadgeViewHolder extends RecyclerView.ViewHolder {
        TextView tvEmoji;
        TextView tvTitle;
        TextView tvDesc;

        public BadgeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEmoji = itemView.findViewById(R.id.tv_badge_emoji);
            tvTitle = itemView.findViewById(R.id.tv_badge_title);
            tvDesc = itemView.findViewById(R.id.tv_badge_desc);
        }
    }
}
