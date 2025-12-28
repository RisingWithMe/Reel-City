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
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.reelcitydemo1010.R;
import com.example.reelcitydemo1010.Utils.ImageLoader;
import com.example.reelcitydemo1010.model.Location;
import com.example.reelcitydemo1010.model.Movie;
import com.example.reelcitydemo1010.model.Scene;
import com.example.reelcitydemo1010.viewmodel.SceneDetailViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.Locale;

/**
 * 剧照详情页面 Activity
 * 展示剧照的详细信息，包括图片、介绍、所属电影和拍摄地点
 */
public class SceneDetailActivity extends AppCompatActivity {

    /** 用于传递电影 ID 的 Intent Extra 键 */
//    public static final String EXTRA_MOVIE_ID = "extra_movie_id";
    /** 用于传递地点 ID 的 Intent Extra 键 */
//    public static final String EXTRA_LOCATION_ID = "extra_location_id";
    public static final String EXTRA_SCENE_ID = "extra_scene_id";

    private SceneDetailViewModel viewModel;
    private ImageView ivSceneImage;
    private TextView tvMovieTitle;
    private TextView tvLocationName;
    private TextView tvSceneIntroduction;
    private TextView tvDetailLocation;
    private TextView tvCoordinates;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scene_detail);
        // 从 Intent 中获取电影 ID 和地点 ID
        Intent intent = getIntent();

        int sceneId = intent.getIntExtra(EXTRA_SCENE_ID, -1);
        if (sceneId == -1 ) {
            Toast.makeText(this, "无效的剧照信息", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

//        int movieId = intent.getIntExtra(EXTRA_MOVIE_ID, -1);
//        int locationId = intent.getIntExtra(EXTRA_LOCATION_ID, -1);
//
//        if (movieId == -1 || locationId == -1) {
//            Toast.makeText(this, "无效的剧照信息", Toast.LENGTH_SHORT).show();
//            finish();
//            return;
//        }

        // 初始化 UI 组件
        initViews();
        // 初始化并观察 ViewModel
        setupViewModel();
        // 开始加载剧照详情数据
        viewModel.loadSceneDetails(sceneId);
    }

    /**
     * 初始化界面控件
     */
    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        ivSceneImage = findViewById(R.id.iv_scene_image);
        tvMovieTitle = findViewById(R.id.tv_movie_title);
        tvLocationName = findViewById(R.id.tv_location_name);
        tvSceneIntroduction = findViewById(R.id.tv_scene_introduction);
        tvDetailLocation = findViewById(R.id.tv_detail_location);
        tvCoordinates = findViewById(R.id.tv_coordinates);
        progressBar = findViewById(R.id.progress_bar);

        // 设置跳转到电影详情的按钮
        MaterialButton btnMovieDetail = findViewById(R.id.btn_movie_detail);
        btnMovieDetail.setOnClickListener(v -> navigateToMovieDetail());

        // 设置跳转到地点详情的按钮
        MaterialButton btnLocationDetail = findViewById(R.id.btn_location_detail);
        btnLocationDetail.setOnClickListener(v -> navigateToLocationDetail());

        // 设置在地图上查看按钮
        MaterialButton btnViewOnMap = findViewById(R.id.btn_view_on_map);
        btnViewOnMap.setOnClickListener(v -> navigateToMap());
    }

    /**
     * 初始化 ViewModel 并观察其数据变化
     */
    private void setupViewModel() {
        viewModel = new ViewModelProvider(
                this,
                ViewModelProvider.AndroidViewModelFactory.getInstance(getApplication())
        ).get(SceneDetailViewModel.class);

        // 观察剧照数据
        viewModel.getScene().observe(this, this::bindScene);
        // 观察电影数据
        viewModel.getMovie().observe(this, this::bindMovie);
        // 观察地点数据
        viewModel.getLocation().observe(this, this::bindLocation);
        // 观察加载状态
        viewModel.getLoadingState().observe(this, isLoading -> {
            if (isLoading != null && isLoading) {
                progressBar.setVisibility(View.VISIBLE);
            } else {
                progressBar.setVisibility(View.GONE);
            }
        });
        // 观察错误状态
        viewModel.getErrorState().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * 将剧照数据绑定到 UI
     */
    private void bindScene(Scene scene) {
        if (scene == null) {
            Toast.makeText(this, "剧照数据加载失败", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 加载剧照图片
        ImageLoader.loadImage(ivSceneImage, scene.getImageUrl(), ivSceneImage);

        // 设置剧照介绍
        tvSceneIntroduction.setText(scene.getIntroduction());

        // 设置详细地点
        if (scene.getDetailLocation() != null && !scene.getDetailLocation().isEmpty()) {
            tvDetailLocation.setText(scene.getDetailLocation());
        } else {
            tvDetailLocation.setText("未指定详细位置");
        }

        // 设置坐标
        String coordinates = String.format(Locale.getDefault(),
                "坐标：%.6f, %.6f",
                scene.getLatitude(),
                scene.getLongitude());
        tvCoordinates.setText(coordinates);
    }

    /**
     * 将电影数据绑定到 UI
     */
    private void bindMovie(Movie movie) {
        if (movie != null) {
            tvMovieTitle.setText(movie.getTitle());
        }
    }

    /**
     * 将地点数据绑定到 UI
     */
    private void bindLocation(Location location) {
        if (location != null) {
            tvLocationName.setText(location.getLocationName());
        }
    }

    /**
     * 跳转到电影详情页
     */
    private void navigateToMovieDetail() {
        if (viewModel.getCurrentMovie() != null) {
            Intent intent = new Intent(this, MovieDetailActivity.class);
            intent.putExtra(MovieDetailActivity.EXTRA_MOVIE_ID, viewModel.getCurrentMovie().getId());
            startActivity(intent);
        }
    }

    /**
     * 跳转到地点详情页
     */
    private void navigateToLocationDetail() {
        if (viewModel.getCurrentLocation() != null) {
            Intent intent = new Intent(this, LocationDetailActivity.class);
            intent.putExtra(LocationDetailActivity.EXTRA_LOCATION_ID, viewModel.getCurrentLocation().getId());
            startActivity(intent);
        }
    }

    /**
     * 跳转到地图页面，聚焦该剧照位置
     */
    private void navigateToMap() {
        if (viewModel.getCurrentScene() != null) {
            Intent intent = new Intent(this, CityActivity.class);
            intent.putExtra(CityActivity.EXTRA_PRESELECTED_SCENE_ID, viewModel.getCurrentScene().getSceneId());
            startActivity(intent);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

    }
}