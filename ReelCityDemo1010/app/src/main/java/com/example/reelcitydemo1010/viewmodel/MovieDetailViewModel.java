package com.example.reelcitydemo1010.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.reelcitydemo1010.model.Location;
import com.example.reelcitydemo1010.model.Movie;
import com.example.reelcitydemo1010.model.Scene;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MovieDetailViewModel extends BaseModel {

    private final MutableLiveData<Movie> movieLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<Location>> locationsLiveData =
            new MutableLiveData<>(Collections.emptyList());
    private final MutableLiveData<List<Scene>> scenesLiveData =
            new MutableLiveData<>(Collections.emptyList());  // 新增剧照 LiveData
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    public MovieDetailViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<Movie> getMovie() {
        return movieLiveData;
    }

    public LiveData<List<Location>> getLocations() {
        return locationsLiveData;
    }

    public LiveData<List<Scene>> getScenes() {
        return scenesLiveData;  // 新增方法
    }

    public void loadMovieDetails(int movieId) {
        loadingLiveData.setValue(true);
        executorService.execute(() -> {
            try {
                Movie movie = repository.getMovieById(movieId);
                List<Location> locations = repository.getLocationsByMovie(movieId);
                List<Scene> scenes = repository.getScenesByMovieId(movieId);  // 新增：获取剧照
                movieLiveData.postValue(movie);
                locationsLiveData.postValue(locations);
                scenesLiveData.postValue(scenes);  // 新增：发布剧照数据
                errorLiveData.postValue(null);
            } catch (Exception ex) {
                errorLiveData.postValue(ex.getMessage());
            } finally {
                loadingLiveData.postValue(false);
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executorService.shutdownNow();
    }
}