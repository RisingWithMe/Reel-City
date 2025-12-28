package com.example.reelcitydemo1010.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.reelcitydemo1010.R;
import com.example.reelcitydemo1010.Utils.BottomNavigationActivity;
import com.example.reelcitydemo1010.adapter.MovieAdapter;
import com.example.reelcitydemo1010.model.DatabaseHelper;
import com.example.reelcitydemo1010.model.Movie;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

public class MovieActivity extends BottomNavigationActivity {
    private RecyclerView rvMovies;
    private final DatabaseHelper databaseHelper = new DatabaseHelper(this);
//    private BottomNavigationView bottomNavigationView;
    private MovieAdapter movieAdapter;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie);
        rvMovies = findViewById(R.id.rv_movies);
        ImageView ivSearch = findViewById(R.id.iv_search);
        // 这里可以添加电影相关的界面和逻辑
        // Setup movies RecyclerView
        setupMoviesRecyclerView();
        // Setup bottom navigation
        setupBottomNavigation(this, R.id.nav_movie);
        ivSearch.setOnClickListener(v -> {
            Intent intent = new Intent(MovieActivity.this, SearchActivity.class);
            startActivity(intent);
        });
    }
    private void setupMoviesRecyclerView() {
        List<Movie> allMovies = databaseHelper.getAllMovies();
        // 创建电影适配器并设置给RecyclerView
        movieAdapter = new MovieAdapter(allMovies);
        movieAdapter.setOnItemClickListener(movie -> openMovieDetail(movie.getId()));
        // 设置水平线性布局管理器
        GridLayoutManager gridLayoutManager = new GridLayoutManager(this, 3);
        rvMovies.setLayoutManager(gridLayoutManager);
        rvMovies.setAdapter(movieAdapter);
    }

    private void openMovieDetail(int movieId) {
        Intent intent = new Intent(MovieActivity.this, MovieDetailActivity.class);
        intent.putExtra(MovieDetailActivity.EXTRA_MOVIE_ID, movieId);
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}
