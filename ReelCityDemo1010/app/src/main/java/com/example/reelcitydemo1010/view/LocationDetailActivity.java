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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.reelcitydemo1010.R;
import com.example.reelcitydemo1010.Utils.ImageLoader;
import com.example.reelcitydemo1010.adapter.MovieAdapter;
import com.example.reelcitydemo1010.adapter.SceneAdapter;
import com.example.reelcitydemo1010.model.Location;
import com.example.reelcitydemo1010.model.Movie;
import com.example.reelcitydemo1010.model.Scene;
import com.example.reelcitydemo1010.viewmodel.LocationDetailViewModel;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class LocationDetailActivity extends AppCompatActivity {

    public static final String EXTRA_LOCATION_ID = "extra_location_id";

    private LocationDetailViewModel viewModel;

    // Views
    private ImageView ivLocationImage;
    private TextView tvLocationName;
    private TextView tvLocationTagline;
    private TextView tvLocationIntro;
    private RecyclerView rvMovies;
    private RecyclerView rvScenes;
    private MaterialButton btnCheckIn;
    private MaterialButton btnOpenMap;
    private ProgressBar progressBar;

    // Adapters
    private MovieAdapter movieAdapter;
    private SceneAdapter sceneAdapter;

    // Data
    private int locationId;
    private Location currentLocation;
    private List<Movie> movieList = new ArrayList<>();
    private List<Scene> sceneList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_location_detail);

        locationId = getIntent().getIntExtra(EXTRA_LOCATION_ID, -1);
        if (locationId == -1) {
            finish();
            return;
        }

        initViews();
        setupAdapters();
        setupViewModel();
        viewModel.loadLocation(locationId);
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        ivLocationImage = findViewById(R.id.iv_location_image);
        tvLocationName = findViewById(R.id.tv_location_name);
        tvLocationTagline = findViewById(R.id.tv_location_tagline);
        tvLocationIntro = findViewById(R.id.tv_location_intro);
        rvMovies = findViewById(R.id.rv_movies);
        rvScenes = findViewById(R.id.rv_scenes);
        btnCheckIn = findViewById(R.id.btn_check_in);
        btnOpenMap = findViewById(R.id.btn_open_map);
        progressBar = findViewById(R.id.progress_bar);

        // 设置RecyclerView
        rvMovies.setLayoutManager(new LinearLayoutManager(this,
                LinearLayoutManager.HORIZONTAL, false));
        rvScenes.setLayoutManager(new LinearLayoutManager(this));

        btnCheckIn.setOnClickListener(v ->
                viewModel.checkInLocation(locationId));

        btnOpenMap.setOnClickListener(v -> {
//            if (currentLocation == null) {
//                Toast.makeText(this,
//                        R.string.location_detail_no_locations, Toast.LENGTH_SHORT).show();
//                return;
//            }
//            ArrayList<Integer> ids = new ArrayList<>();
//            ids.add(currentLocation.getId());
            startActivity(CityActivity.createIntent(this));
        });
    }

    private void setupAdapters() {
        // 电影适配器 - 水平布局，设置固定宽度
        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int itemWidth = (int) (screenWidth * 0.35); // 35%屏幕宽度
        movieAdapter = new MovieAdapter(movieList, itemWidth);
        movieAdapter.setOnItemClickListener(movie -> {
            Intent intent = new Intent(this, MovieDetailActivity.class);
            intent.putExtra(MovieDetailActivity.EXTRA_MOVIE_ID, movie.getId());
            startActivity(intent);
        });
        rvMovies.setAdapter(movieAdapter);

        // 剧照适配器
        sceneAdapter = new SceneAdapter(sceneList, this);
        sceneAdapter.setOnItemClickListener(Scene -> {
            Intent intent = new Intent(this, SceneDetailActivity.class);
            intent.putExtra(SceneDetailActivity.EXTRA_SCENE_ID, Scene.getSceneId());
            startActivity(intent);
        });
//        sceneAdapter.setOnItemClickListener(scene -> {
//            // SceneAdapter内部已经处理了跳转，这里只需要传递点击事件
//        });
        rvScenes.setAdapter(sceneAdapter);
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(
                this,
                ViewModelProvider.AndroidViewModelFactory.getInstance(getApplication())
        ).get(LocationDetailViewModel.class);

        // 观察地点数据
        viewModel.getLocation().observe(this, this::bindLocation);

        // 观察电影数据
        viewModel.getMovies().observe(this, movies -> {
            if (movies != null && !movies.isEmpty()) {
                movieList.clear();
                movieList.addAll(movies);
                movieAdapter.updateData(movieList);
                rvMovies.setVisibility(View.VISIBLE);
            } else {
                rvMovies.setVisibility(View.GONE);
            }
        });

        // 观察剧照数据
        viewModel.getScenes().observe(this, scenes -> {
            if (scenes != null && !scenes.isEmpty()) {
                sceneList.clear();
                sceneList.addAll(scenes);
                sceneAdapter.updateData(sceneList);
                rvScenes.setVisibility(View.VISIBLE);
            } else {
                rvScenes.setVisibility(View.GONE);
            }
        });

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

        // 观察签到状态
        viewModel.getCheckInState().observe(this, this::updateCheckInButton);

        // 观察签到结果
        viewModel.getCheckInResult().observe(this, result -> {
            if (result == null) return;
            if (result) {
                Toast.makeText(this,
                        R.string.location_detail_checked_in, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this,
                        R.string.location_detail_check_in_done, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void bindLocation(Location location) {
        if (location == null) {
            finish();
            return;
        }
        currentLocation = location;

        // 加载地点图片
        ImageLoader.loadImage(ivLocationImage, location.getSceneImageUrl(), ivLocationImage);

        // 设置地点名称
        tvLocationName.setText(location.getLocationName());

        // 设置地点标语
        tvLocationTagline.setText(
                getString(R.string.location_detail_tagline_template, location.getLocationName()));

        // 设置地点介绍
        tvLocationIntro.setText(location.getIntroduction());
    }

    private void updateCheckInButton(Boolean checkedIn) {
        if (checkedIn != null && checkedIn) {
            btnCheckIn.setEnabled(false);
            btnCheckIn.setText(R.string.location_detail_checked_in);
        } else {
            btnCheckIn.setEnabled(true);
            btnCheckIn.setText(R.string.location_detail_check_in);
        }
    }

    // 在Activity销毁时清理
    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}