package com.example.reelcitydemo1010.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reelcitydemo1010.R;
import com.example.reelcitydemo1010.Utils.BottomNavigationActivity;
import com.example.reelcitydemo1010.adapter.BadgeAdapter;
import com.example.reelcitydemo1010.model.UserStats;
import com.example.reelcitydemo1010.viewmodel.ProfileViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.imageview.ShapeableImageView;

public class ProfileActivity extends BottomNavigationActivity {

    private TextView tvTotalCheckins;
    private TextView tvRoutesCreated;
    private TextView tvRoutesCollected;
    private LinearLayout badgeDescLayout;
    private ImageView badgeArrow;
    private BadgeAdapter badgeAdapter;
    private ProfileViewModel viewModel;
    private boolean badgeExpanded = false;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        initViews();
        setupRecycler();
        setupViewModel();
        setupShortcuts();
        setupBottomNavigation(this, R.id.nav_profile);
    }

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.refreshProfile();
    }

    private void initViews() {
        setSupportActionBar(findViewById(R.id.toolbar));
        tvTotalCheckins = findViewById(R.id.tv_total_checkins);
        tvRoutesCreated = findViewById(R.id.tv_routes_created);
        tvRoutesCollected = findViewById(R.id.tv_routes_collected);
        badgeDescLayout = findViewById(R.id.layout_badge_desc);
        badgeArrow = findViewById(R.id.iv_badge_arrow);
        findViewById(R.id.layout_badge_header).setOnClickListener(v -> toggleBadgeDesc());
        ShapeableImageView avatar = findViewById(R.id.iv_avatar);
        avatar.setOnClickListener(v ->
                Toast.makeText(this, R.string.profile_avatar_tip, Toast.LENGTH_SHORT).show());
    }

    private void setupRecycler() {
        RecyclerView rvBadges = findViewById(R.id.rv_badges);
        rvBadges.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        badgeAdapter = new BadgeAdapter();
        rvBadges.setAdapter(badgeAdapter);
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(
                this,
                ViewModelProvider.AndroidViewModelFactory.getInstance(getApplication())
        ).get(ProfileViewModel.class);

        viewModel.getStats().observe(this, this::bindStats);
        viewModel.getBadges().observe(this, badges -> badgeAdapter.submitList(badges));
    }

    private void setupShortcuts() {
        CardView myCheckins = findViewById(R.id.card_my_checkins);
        CardView myRoutes = findViewById(R.id.card_my_routes);
        CardView settings = findViewById(R.id.card_settings);
        View.OnClickListener comingSoon = v ->
                Toast.makeText(this, R.string.profile_coming_soon, Toast.LENGTH_SHORT).show();
        myCheckins.setOnClickListener(comingSoon);
        myRoutes.setOnClickListener(comingSoon);
        settings.setOnClickListener(comingSoon);
    }

    private void bindStats(UserStats stats) {
        if (stats == null) return;
        tvTotalCheckins.setText(String.valueOf(stats.getCheckInCount()));
        tvRoutesCreated.setText(String.valueOf(stats.getRoutesCreated()));
        tvRoutesCollected.setText(String.valueOf(stats.getRoutesCollected()));
    }

    private void toggleBadgeDesc() {
        badgeExpanded = !badgeExpanded;
        badgeDescLayout.setVisibility(badgeExpanded ? View.VISIBLE : View.GONE);
        badgeArrow.setRotation(badgeExpanded ? 180f : 0f);
    }

}
