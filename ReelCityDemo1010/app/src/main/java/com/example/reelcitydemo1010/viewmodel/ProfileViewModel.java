package com.example.reelcitydemo1010.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.reelcitydemo1010.model.Badge;
import com.example.reelcitydemo1010.model.UserStats;
import com.example.reelcitydemo1010.repository.UserProgressRepository;

import java.util.ArrayList;
import java.util.List;

public class ProfileViewModel extends AndroidViewModel {

    private final UserProgressRepository progressRepository;
    private final MutableLiveData<UserStats> statsLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<Badge>> badgesLiveData = new MutableLiveData<>(new ArrayList<>());

    public ProfileViewModel(@NonNull Application application) {
        super(application);
        progressRepository = new UserProgressRepository(application.getApplicationContext());
        refreshProfile();
    }

    public LiveData<UserStats> getStats() {
        return statsLiveData;
    }

    public LiveData<List<Badge>> getBadges() {
        return badgesLiveData;
    }

    public void refreshProfile() {
        UserStats stats = progressRepository.getUserStats();
        statsLiveData.setValue(stats);
        badgesLiveData.setValue(buildBadges(stats));
    }

    private List<Badge> buildBadges(UserStats stats) {
        List<Badge> badges = new ArrayList<>();
        badges.add(new Badge("🥇", "港影新人", "打卡 ≥1", stats.getCheckInCount() >= 1));
        badges.add(new Badge("🥈", "港影行者", "打卡 ≥5", stats.getCheckInCount() >= 5));
        badges.add(new Badge("🥉", "路线收藏家", "收藏路线 ≥1", stats.getRoutesCollected() >= 1));
        return badges;
    }
}
