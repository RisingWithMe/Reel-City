package com.example.reelcitydemo1010.view;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.reelcitydemo1010.R;
import com.example.reelcitydemo1010.adapter.MovieAdapter;
import com.example.reelcitydemo1010.viewmodel.SearchViewModel;

import java.util.ArrayList;

public class SearchActivity extends AppCompatActivity {

    private SearchViewModel searchViewModel;
    private MovieAdapter movieAdapter;
    private ProgressBar progressBar;
    private TextView emptyStateView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        setupToolbar();
        initViews();
        setupRecyclerView();
        initViewModel();
        configureSearchView();
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void initViews() {
        progressBar = findViewById(R.id.progress_bar);
        emptyStateView = findViewById(R.id.tv_empty_state);
    }

    private void setupRecyclerView() {
        RecyclerView recyclerView = findViewById(R.id.rv_search_results);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        movieAdapter = new MovieAdapter(new ArrayList<>());
        recyclerView.setAdapter(movieAdapter);
        movieAdapter.setOnItemClickListener(movie -> openMovieDetail(movie.getId()));
    }

    private void initViewModel() {
        searchViewModel = new ViewModelProvider(
                this,
                ViewModelProvider.AndroidViewModelFactory.getInstance(getApplication())
        ).get(SearchViewModel.class);

        searchViewModel.getSearchResults().observe(this, movies -> {
            movieAdapter.updateData(movies);
            boolean hasData = movies != null && !movies.isEmpty();
            emptyStateView.setVisibility(hasData ? View.GONE : View.VISIBLE);
        });

        searchViewModel.getLoadingState().observe(this, isLoading -> {
            if (isLoading != null && isLoading) {
                progressBar.setVisibility(View.VISIBLE);
                emptyStateView.setVisibility(View.GONE);
            } else {
                progressBar.setVisibility(View.GONE);
                if (movieAdapter != null && movieAdapter.getItemCount() == 0) {
                    emptyStateView.setVisibility(View.VISIBLE);
                }
            }
        });

        searchViewModel.getErrorState().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void configureSearchView() {
        SearchView searchView = findViewById(R.id.search_view);
        searchView.setIconifiedByDefault(false);
        searchView.setQueryHint(getString(R.string.search_hint));
        searchView.requestFocus();
        searchView.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                performSearch(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                return false;
            }
        });
    }

    private void performSearch(String query) {
        searchViewModel.searchMovies(query);
    }

    private void openMovieDetail(int movieId) {
        startActivity(new Intent(this, MovieDetailActivity.class)
                .putExtra(MovieDetailActivity.EXTRA_MOVIE_ID, movieId));
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}
