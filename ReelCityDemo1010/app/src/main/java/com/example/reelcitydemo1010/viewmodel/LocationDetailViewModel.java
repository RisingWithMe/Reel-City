package com.example.reelcitydemo1010.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.reelcitydemo1010.model.Location;
import com.example.reelcitydemo1010.model.Movie;
import com.example.reelcitydemo1010.model.Scene;
import com.example.reelcitydemo1010.repository.UserProgressRepository;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LocationDetailViewModel extends BaseModel {

    private final MutableLiveData<Location> locationLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<Movie>> moviesLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<Scene>> scenesLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> checkInStateLiveData = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> checkInResultLiveData = new MutableLiveData<>();
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final UserProgressRepository progressRepository;

    public LocationDetailViewModel(@NonNull Application application) {
        super(application);
        progressRepository = new UserProgressRepository(application.getApplicationContext());
    }

    public LiveData<Location> getLocation() {
        return locationLiveData;
    }

    public LiveData<List<Movie>> getMovies() {
        return moviesLiveData;
    }

    public LiveData<List<Scene>> getScenes() {
        return scenesLiveData;
    }

    public void loadLocation(int locationId) {
        loadingLiveData.setValue(true);
        executorService.execute(() -> {
            try {
                Location location = repository.getLocationById(locationId);
                if (location != null) {
                    // 获取与该地点相关的所有电影
                    List<Movie> movies = repository.getMoviesByLocation(locationId);
                    // 获取该地点的所有剧照
                    List<Scene> scenes = repository.getScenesByLocation(locationId);

                    locationLiveData.postValue(location);
                    moviesLiveData.postValue(movies);
                    scenesLiveData.postValue(scenes);
                    checkInStateLiveData.postValue(
                            progressRepository.hasVisitedLocation(location.getId()));
                } else {
                    locationLiveData.postValue(null);
                    moviesLiveData.postValue(null);
                    scenesLiveData.postValue(null);
                    checkInStateLiveData.postValue(false);
                }
                errorLiveData.postValue(null);
            } catch (Exception e) {
                errorLiveData.postValue(e.getMessage());
            } finally {
                loadingLiveData.postValue(false);
            }
        });
    }

    public void checkInLocation(int locationId) {
        executorService.execute(() -> {
            boolean success = progressRepository.markLocationVisited(locationId);
            checkInStateLiveData.postValue(
                    progressRepository.hasVisitedLocation(locationId));
            checkInResultLiveData.postValue(success);
            if (!success) {
                errorLiveData.postValue(null);
            }
        });
    }

    public LiveData<Boolean> getCheckInState() {
        return checkInStateLiveData;
    }

    public LiveData<Boolean> getCheckInResult() {
        return checkInResultLiveData;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executorService.shutdownNow();
    }
}