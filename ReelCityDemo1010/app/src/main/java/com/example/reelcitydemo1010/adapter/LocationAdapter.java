package com.example.reelcitydemo1010.adapter;

import static com.example.reelcitydemo1010.Utils.ImageLoader.loadImage;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.reelcitydemo1010.R;
import com.example.reelcitydemo1010.Utils.ImageLoader;
import com.example.reelcitydemo1010.model.Location;
import com.example.reelcitydemo1010.view.LocationDetailActivity;

import java.util.List;

public class LocationAdapter extends RecyclerView.Adapter<LocationAdapter.LocationViewHolder> {

    private List<Location> locationList;
    private Context context;
    private OnItemClickListener onItemClickListener;
    //ImageLoader imageLoader = new ImageLoader();

    public LocationAdapter(List<Location> locationList) {
        this.locationList = locationList;
    }

    @NonNull
    @Override
    public LocationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_location, parent, false);
        return new LocationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LocationViewHolder holder, int position) {
        Location location = locationList.get(position);
        // 使用Glide加载图片
        loadImage(holder.itemView, location.getSceneImageUrl(), holder.ivLocation);
        holder.tvLocationName.setText(location.getLocationName());
        holder.tvMovieCount.setText(location.getIntroduction());

        holder.itemView.setOnClickListener(v -> {
            if (onItemClickListener != null) {
                onItemClickListener.onItemClick(location);
            }
            // 嵌套在 adapter 中的跳转，速度较慢
//            navigateToLocationDetail(location);
        });
    }

    @Override
    public int getItemCount() {
        return locationList.size();
    }

    // 更新数据的方法
    public void updateData(List<Location> newLocationList) {
        this.locationList = newLocationList;
        notifyDataSetChanged();
    }

    // 设置点击监听器
    public interface OnItemClickListener {
        void onItemClick(Location location);
    }

    private void navigateToLocationDetail(Location location) {
        Intent intent = new Intent(context, LocationDetailActivity.class);
        intent.putExtra(LocationDetailActivity.EXTRA_LOCATION_ID, location.getId());
        context.startActivity(intent);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }

    public static class LocationViewHolder extends RecyclerView.ViewHolder {
        ImageView ivLocation;
        TextView tvLocationName;
        TextView tvMovieCount;
        RatingBar ratingBar;

        public LocationViewHolder(@NonNull View itemView) {
            super(itemView);
            ivLocation = itemView.findViewById(R.id.iv_location);
            tvLocationName = itemView.findViewById(R.id.tv_location_name);
            tvMovieCount = itemView.findViewById(R.id.tv_movie_count);
            ratingBar = itemView.findViewById(R.id.rating_bar);
        }
    }
}
