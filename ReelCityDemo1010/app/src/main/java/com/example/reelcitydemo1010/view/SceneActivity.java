package com.example.reelcitydemo1010.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.reelcitydemo1010.R;
import com.example.reelcitydemo1010.Utils.BottomNavigationActivity;
import com.example.reelcitydemo1010.adapter.SceneAdapter;
import com.example.reelcitydemo1010.model.DatabaseHelper;
import com.example.reelcitydemo1010.model.Scene;

import java.util.List;

public class SceneActivity extends BottomNavigationActivity {
    private RecyclerView rvScene;
    private SceneAdapter sceneAdapter;
    private DatabaseHelper databaseHelper = new DatabaseHelper(this);
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scene);
        rvScene = findViewById(R.id.rv_scenes);
        ImageView ivSearch = findViewById(R.id.iv_search);
        // 这里可以添加位置相关的界面和逻辑
        // Setup Scene RecyclerView
        setupSceneRecyclerView();
        // Setup bottom navigation
        setupBottomNavigation(this, R.id.nav_scene);
        ivSearch.setOnClickListener(v -> {
            Intent intent = new Intent(this, SearchActivity.class);
            startActivity(intent);
        });
    }
    private void setupSceneRecyclerView() {
        List<Scene> allScene  = databaseHelper.getAllScenes();
        sceneAdapter = new SceneAdapter(allScene,this);
        sceneAdapter.setOnItemClickListener(Scene -> openSceneDetail( Scene.getSceneId()));
        // 设置垂直线性布局管理器（默认方向-垂直）
        rvScene.setLayoutManager(new LinearLayoutManager(this));
        rvScene.setAdapter(sceneAdapter);
    }

    private void openSceneDetail(int sceneId) {
        Intent intent = new Intent(SceneActivity.this, SceneDetailActivity.class);
        intent.putExtra(SceneDetailActivity.EXTRA_SCENE_ID, sceneId);
        startActivity(intent);
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}
