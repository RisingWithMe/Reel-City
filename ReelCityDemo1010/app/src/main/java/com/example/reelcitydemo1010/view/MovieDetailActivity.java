package com.example.reelcitydemo1010.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.reelcitydemo1010.R;
import com.example.reelcitydemo1010.Utils.ImageLoader;
import com.example.reelcitydemo1010.adapter.SceneAdapter;  // 改为 SceneAdapter
import com.example.reelcitydemo1010.model.Location;
import com.example.reelcitydemo1010.model.Movie;
import com.example.reelcitydemo1010.model.Scene;  // 导入 Scene 模型
import com.example.reelcitydemo1010.viewmodel.MovieDetailViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * 电影详情页面 Activity
 * 展示电影的基本信息、相关剧照列表，并提供跳转到打卡点地图的功能。
 */
public class MovieDetailActivity extends AppCompatActivity {

    /** 用于在启动此 Activity 时传递电影 ID 的 Intent Extra 键 */
    public static final String EXTRA_MOVIE_ID = "extra_movie_id";

    private MovieDetailViewModel viewModel;         // ViewModel，用于加载和管理电影及地点数据
    private ImageView ivPoster;                     // 电影海报图片
    private TextView tvTitle;                       // 电影标题
    private TextView tvYear;                        // 电影年份 + 香港故事标识
    private TextView tvDescription;                 // 电影剧情简介
    private TextView tvReview;                      // 电影影评
    private TextView tvHongKongIntro;               // 香港故事介绍文本
    private TextView tvScenesEmpty;                 // 无剧照数据时的提示文本
    private TextView tvScenesHeader;                // 剧照列表标题
    private ChipGroup chipGroup;                    // 用于显示地点标签（Chip）的容器
    private SceneAdapter sceneAdapter;              // 剧照列表的 RecyclerView 适配器
    private ProgressBar progressBar;                // 加载进度条
    private final List<Location> currentLocations = new ArrayList<>(); // 缓存当前电影关联的地点列表
    private final List<Scene> currentScenes = new ArrayList<>();      // 缓存当前电影关联的剧照列表

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_detail);

        // 从 Intent 中获取电影 ID
        int movieId = getIntent().getIntExtra(EXTRA_MOVIE_ID, -1);
        if (movieId == -1) {
            // 若未传入有效 ID，直接关闭 Activity
            finish();
            return;
        }

        // 初始化 UI 组件
        initViews();
        // 设置剧照列表 RecyclerView
        setupRecyclerView();
        // 初始化并观察 ViewModel
        setupViewModel();
        // 开始加载电影详情数据
        viewModel.loadMovieDetails(movieId);
    }

    /**
     * 初始化界面控件，包括 Toolbar、各 TextView、按钮等
     */
    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        ivPoster = findViewById(R.id.iv_movie_poster);
        tvTitle = findViewById(R.id.tv_movie_title);
        tvYear = findViewById(R.id.tv_movie_year);
        tvDescription = findViewById(R.id.tv_movie_description);
        tvReview = findViewById(R.id.tv_movie_review);
        tvHongKongIntro = findViewById(R.id.tv_hk_intro);
        tvScenesEmpty = findViewById(R.id.tv_locations_empty); // 重用原来的 ID，但语义改为剧照
        tvScenesHeader = findViewById(R.id.tv_locations_header); // 重用原来的 ID，但语义改为剧照
        chipGroup = findViewById(R.id.chip_group_locations);
        progressBar = findViewById(R.id.progress_bar);

        // 修改标题文本
        tvScenesHeader.setText("电影剧照");
        tvScenesEmpty.setText("暂无剧照数据");

        // 为"打卡点地图"按钮设置点击监听器
        MaterialButton btnMovieMap = findViewById(R.id.btn_movie_create_check_in_point);
        btnMovieMap.setOnClickListener(v -> navigateToCityForMovie());
    }

    /**
     * 配置剧照列表的 RecyclerView
     */
    private void setupRecyclerView() {
        RecyclerView rvScenes = findViewById(R.id.rv_movie_locations);
        rvScenes.setLayoutManager(new LinearLayoutManager(this));

        // 修改这里：传入 Context (this)
        sceneAdapter = new SceneAdapter(new ArrayList<>(), this);
        rvScenes.setAdapter(sceneAdapter);

        // 可以移除原来的点击监听，因为已经在 Adapter 中处理
        // 或者保留它，如果你有特殊的点击处理逻辑
        sceneAdapter.setOnItemClickListener(Scene -> openSceneDetail( Scene.getSceneId()));
            // 如果你有特殊逻辑，可以在这里处理
            // 否则 Adapter 会自动跳转到 SceneDetailActivity
    }

    /**
     * 初始化 ViewModel 并观察其数据变化
     */
    private void setupViewModel() {
        viewModel = new ViewModelProvider(
                this,
                ViewModelProvider.AndroidViewModelFactory.getInstance(getApplication())
        ).get(MovieDetailViewModel.class);

        // 观察电影数据
        viewModel.getMovie().observe(this, this::bindMovie);
        // 观察地点列表
        viewModel.getLocations().observe(this, this::bindLocations);
        // 观察剧照列表（新增）
        viewModel.getScenes().observe(this, this::bindScenes);
        // 观察加载状态，控制进度条显示/隐藏
        viewModel.getLoadingState().observe(this, isLoading -> {
            if (isLoading != null && isLoading) {
                progressBar.setVisibility(View.VISIBLE);
            } else {
                progressBar.setVisibility(View.GONE);
            }
        });
        // 观察错误状态，弹出 Toast 提示
        viewModel.getErrorState().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * 将电影数据绑定到 UI
     */
    private void bindMovie(Movie movie) {
        if (movie == null) {
            finish(); // 数据无效则关闭页面
            return;
        }
        ImageLoader.loadImage(ivPoster, movie.getPosterUrl(), ivPoster);
        tvTitle.setText(movie.getTitle());
        tvYear.setText(String.format(Locale.getDefault(), "%d年拍摄", movie.getYear()));
        tvDescription.setText(movie.getDescription());
        tvReview.setText(movie.getReview());
        tvHongKongIntro.setText(
                getString(R.string.movie_detail_hk_intro_template, movie.getTitle()));
    }

    /**
     * 将地点列表数据绑定到 UI（Chip 标签）
     */
    private void bindLocations(List<Location> locations) {
        currentLocations.clear();
        if (locations != null) {
            currentLocations.addAll(locations);
        }
        // 更新 Chip 标签
        updateChips(locations);
    }

    /**
     * 将剧照列表数据绑定到 UI（RecyclerView）
     */
    private void bindScenes(List<Scene> scenes) {
        currentScenes.clear();
        if (scenes != null) {
            currentScenes.addAll(scenes);
        }

        // 控制"暂无剧照"提示的显示
        boolean hasData = scenes != null && !scenes.isEmpty();
        tvScenesEmpty.setVisibility(hasData ? View.GONE : View.VISIBLE);

        // 更新 RecyclerView 数据
        sceneAdapter.updateData(scenes);

        // 从剧照中提取去重的地点信息用于 Chip 标签
        updateChipsFromScenes(scenes);
    }

    /**
     * 动态生成地点 Chip 标签并添加到 ChipGroup（从地点列表）
     */
    private void updateChips(List<Location> locations) {
        chipGroup.removeAllViews(); // 清空旧标签
        if (locations == null) {
            return;
        }
        int textColor = ContextCompat.getColor(this, R.color.black);
        float strokeWidth = getResources().getDisplayMetrics().density;

        for (Location location : locations) {
            Chip chip = new Chip(this);
            chip.setText(location.getLocationName());
            chip.setChipBackgroundColorResource(R.color.white);
            chip.setChipStrokeColorResource(R.color.gray);
            chip.setChipStrokeWidth(strokeWidth);
            chip.setTextColor(textColor);
            // 点击标签跳转到地点详情
            chip.setOnClickListener(v -> openLocationDetail(location.getId()));
            chipGroup.addView(chip);
        }
    }

    /**
     * 从剧照列表中提取去重的地点信息生成 Chip 标签
     */
    private void updateChipsFromScenes(List<Scene> scenes) {
        chipGroup.removeAllViews(); // 清空旧标签
        if (scenes == null || scenes.isEmpty()) {
            return;
        }

        int textColor = ContextCompat.getColor(this, R.color.black);
        float strokeWidth = getResources().getDisplayMetrics().density;

        // 使用 Set 去重，基于地点名称
        Set<String> locationNames = new HashSet<>();

        for (Scene scene : scenes) {
            String locationName = scene.getLocation_name();
            if (locationName != null && !locationNames.contains(locationName)) {
                locationNames.add(locationName);

                Chip chip = new Chip(this);
                chip.setText(locationName);
                chip.setChipBackgroundColorResource(R.color.white);
                chip.setChipStrokeColorResource(R.color.gray);
                chip.setChipStrokeWidth(strokeWidth);
                chip.setTextColor(textColor);
                // 点击标签可以筛选或跳转（这里简单实现为提示）
                chip.setOnClickListener(v -> {
                    // 可以过滤显示该地点的剧照，或跳转到地点详情
                    Toast.makeText(this, "地点: " + locationName, Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(this, LocationDetailActivity.class);
                    intent.putExtra(LocationDetailActivity.EXTRA_LOCATION_ID, scene.getLocationId());
                    startActivity(intent);
                });
                chipGroup.addView(chip);
            }
        }
    }

    /**
     * 跳转到地点详情页
     */
    private void openLocationDetail(int locationId) {
        Intent intent = new Intent(this, LocationDetailActivity.class);
        intent.putExtra(LocationDetailActivity.EXTRA_LOCATION_ID, locationId);
        startActivity(intent);
    }

    private void openSceneDetail(int sceneId) {
        Intent intent = new Intent(this, SceneDetailActivity.class);
        intent.putExtra(SceneDetailActivity.EXTRA_SCENE_ID, sceneId);
        startActivity(intent);
    }

    /**
     * 跳转到城市打卡地图页面（需传入当前电影的所有地点 ID）---不行
     */
    private void navigateToCityForMovie() {
//        if (currentLocations.isEmpty()) {
//            // 若无地点数据，提示用户
//            Toast.makeText(this, R.string.movie_detail_no_locations, Toast.LENGTH_SHORT).show();
//            return;
//        }
//        // 提取所有地点 ID
//        ArrayList<Integer> ids = new ArrayList<>();
//        for (Location location : currentLocations) {
//            ids.add(location.getId());
//        }
//        // 启动 CityActivity，并携带地点 ID 列表
//        startActivity(CityActivity.createIntent(this, ids));
        startActivity(CityActivity.createIntent(this));
    }

    // 在Activity销毁时清理
    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}