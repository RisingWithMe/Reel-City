package com.example.reelcitydemo1010.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reelcitydemo1010.R;
import com.example.reelcitydemo1010.Utils.ImageLoader;
import com.example.reelcitydemo1010.model.Scene;
import com.example.reelcitydemo1010.view.SceneDetailActivity;

import java.util.List;

public class SceneAdapter extends RecyclerView.Adapter<SceneAdapter.SceneViewHolder> {

    private List<Scene> sceneList;
    private OnItemClickListener listener;
    private Context context; // 添加 Context 引用

    public interface OnItemClickListener {
        void onItemClick(Scene scene);
    }

    public SceneAdapter(List<Scene> sceneList, Context context) {
        this.sceneList = sceneList;
        this.context = context;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void updateData(List<Scene> newList) {
        this.sceneList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SceneViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_scene, parent, false);
        return new SceneViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SceneViewHolder holder, int position) {
        Scene scene = sceneList.get(position);
        holder.bind(scene);

        holder.itemView.setOnClickListener(v -> {
            // 先调用自定义监听器（如果有）
            if (listener != null) {
                listener.onItemClick(scene);
            }
            // 我的老安卓似乎不支持adapter设置跳转
            // 跳转到 SceneDetailActivity
            // 嵌套在 adapter 中的跳转，速度较慢
//            navigateToSceneDetail(scene);
        });
    }

    @Override
    public int getItemCount() {
        return sceneList != null ? sceneList.size() : 0;
    }

    /**
     * 跳转到剧照详情页面
     */
    private void navigateToSceneDetail(Scene scene) {
        Intent intent = new Intent(context, SceneDetailActivity.class);
        intent.putExtra(SceneDetailActivity.EXTRA_SCENE_ID, scene.getSceneId());
        context.startActivity(intent);
    }

    static class SceneViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivScene;
        private final TextView tvSceneIntroduction;
        private final TextView tvSceneMovie;
        private final TextView tvSceneLocation;

        public SceneViewHolder(@NonNull View itemView) {
            super(itemView);
            ivScene = itemView.findViewById(R.id.iv_scene);
            tvSceneIntroduction = itemView.findViewById(R.id.tv_scene_introduction);
            tvSceneMovie = itemView.findViewById(R.id.tv_scene_movie);
            tvSceneLocation = itemView.findViewById(R.id.tv_scene_location);
        }

        public void bind(Scene scene) {
            // 加载剧照图片
            ImageLoader.loadImage(ivScene, scene.getImageUrl(), ivScene);

            // 设置剧照介绍
            tvSceneIntroduction.setText(scene.getIntroduction());

            // 设置电影名称（从 Scene 中获取）
            tvSceneMovie.setText(scene.getMovie_name());

            // 设置详细地点（从 Scene 中获取）
            String detailLocation = scene.getDetailLocation();
            if (detailLocation != null && !detailLocation.isEmpty()) {
                tvSceneLocation.setText(detailLocation);
            } else {
                // 如果没有详细地点，使用地点名称
                tvSceneLocation.setText(scene.getLocation_name());
            }
        }
    }
}