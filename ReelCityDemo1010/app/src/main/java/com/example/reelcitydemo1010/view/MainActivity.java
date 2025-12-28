package com.example.reelcitydemo1010.view;



import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.example.reelcitydemo1010.R;
import com.example.reelcitydemo1010.Utils.BottomNavigationActivity;
import com.example.reelcitydemo1010.adapter.BannerAdapter;
import com.example.reelcitydemo1010.adapter.LocationAdapter;
import com.example.reelcitydemo1010.adapter.MovieAdapter;
import com.example.reelcitydemo1010.model.DatabaseHelper;
import com.example.reelcitydemo1010.model.Location;
import com.example.reelcitydemo1010.model.Movie;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class MainActivity extends BottomNavigationActivity {
    //数据库实例化
    private final DatabaseHelper databaseHelper = new DatabaseHelper(this);
    // UI组件声明
    private ViewPager2 vpBanner;           // 横幅轮播视图
    private RecyclerView rvMovies;         // 电影列表 RecyclerView
    private RecyclerView rvLocations;      // 地点列表 RecyclerView
    private BottomNavigationView bottomNavigationView;  // 底部导航栏---集成至BottomNavigationActivity

    // 适配器声明
    private BannerAdapter bannerAdapter;   // 横幅适配器

    // 横幅相关变量
    private Timer timer;                   // 定时器，用于自动轮播
    private int currentBannerPosition = 0; // 当前横幅位置

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize views
        vpBanner = findViewById(R.id.vp_banner);
        rvMovies = findViewById(R.id.rv_movies);
        rvLocations = findViewById(R.id.rv_locations);
        ImageView ivSearch = findViewById(R.id.iv_search);
        ivSearch.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SearchActivity.class);
            startActivity(intent);
        });

        // Setup banner
        setupBanner();
        // Setup movies RecyclerView
        setupMoviesRecyclerView();
        // Setup locations RecyclerView
        setupLocationsRecyclerView();
        // Setup bottom navigation
        setupBottomNavigation(this, R.id.nav_home);
        // Start banner auto-scroll
        startBannerAutoScroll();
    }

    private void setupBanner() {
        List<Integer> bannerImages = new ArrayList<>();
        bannerImages.add(R.drawable.banner1);   // 添加横幅图片1，2，3
        bannerImages.add(R.drawable.banner2);
        bannerImages.add(R.drawable.banner3);
        // 创建横幅适配器并设置给ViewPager2
        bannerAdapter = new BannerAdapter(bannerImages);
        vpBanner.setAdapter(bannerAdapter);
    }

    private void setupMoviesRecyclerView() {
        List<Movie> allMovies = databaseHelper.getAllMovies();
        // 只取前5条
        List<Movie> limitedMovies = allMovies.size() > 5 ?
                allMovies.subList(0, 5) : allMovies;
        // 创建电影适配器并设置给RecyclerView
        // 电影适配器
        MovieAdapter movieAdapter = new MovieAdapter(limitedMovies, 450);
        movieAdapter.setOnItemClickListener(movie -> openMovieDetail(movie.getId()));
        // 设置水平线性布局管理器
        rvMovies.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvMovies.setAdapter(movieAdapter);
    }

    private void setupLocationsRecyclerView() {
        List<Location> allLocations  = databaseHelper.getAllLocations();
//        // 只取前5条
//        List<Location> limitedLocations = allLocations.size() > 5 ?
//                allLocations.subList(0, 5) : allLocations;
        // 创建地点适配器并设置给RecyclerView
        // 地点适配器
        LocationAdapter locationAdapter = new LocationAdapter(allLocations);
        locationAdapter.setOnItemClickListener(location -> openLocationDetail(location.getId()));
        // 设置垂直线性布局管理器（默认方向-垂直）
        rvLocations.setLayoutManager(new LinearLayoutManager(this));
        rvLocations.setAdapter(locationAdapter);
    }
    /**
     * 启动横幅自动滚动功能
     * 使用定时器每3秒自动切换横幅图片
     */
    private void startBannerAutoScroll() {
        timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                // 在主线程中更新UI
                new Handler(Looper.getMainLooper()).post(() -> {
                    // 计算下一个横幅位置
                    if (currentBannerPosition == bannerAdapter.getItemCount() - 1) {
                        currentBannerPosition = 0;  // 如果是最后一张，回到第一张
                    } else {
                        currentBannerPosition++;    // 否则显示下一张
                    }
                    // 设置当前显示的横幅
                    vpBanner.setCurrentItem(currentBannerPosition);
                });
            }
        }, 3000, 3000); // Scroll every 3 seconds
    }



    private void openMovieDetail(int movieId) {
        Intent intent = new Intent(MainActivity.this, MovieDetailActivity.class);
        intent.putExtra(MovieDetailActivity.EXTRA_MOVIE_ID, movieId);
        startActivity(intent);
    }

    private void openLocationDetail(int locationId) {
        Intent intent = new Intent(MainActivity.this, LocationDetailActivity.class);
        intent.putExtra(LocationDetailActivity.EXTRA_LOCATION_ID, locationId);
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 取消定时器，防止内存泄漏
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }

}
