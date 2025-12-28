package com.example.reelcitydemo1010.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.reelcitydemo1010.model.Location;
import com.example.reelcitydemo1010.model.Movie;
import com.example.reelcitydemo1010.model.Scene;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SceneDetailViewModel extends BaseModel {

    private final MutableLiveData<Scene> sceneLiveData = new MutableLiveData<>();
    private final MutableLiveData<Movie> movieLiveData = new MutableLiveData<>();
    private final MutableLiveData<Location> locationLiveData = new MutableLiveData<>();
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    // 缓存当前数据
    private Scene currentScene;
    private Movie currentMovie;
    private Location currentLocation;

    public SceneDetailViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<Scene> getScene() {
        return sceneLiveData;
    }

    public LiveData<Movie> getMovie() {
        return movieLiveData;
    }

    public LiveData<Location> getLocation() {
        return locationLiveData;
    }

    public Scene getCurrentScene() {
        return currentScene;
    }

    public Movie getCurrentMovie() {
        return currentMovie;
    }

    public Location getCurrentLocation() {
        return currentLocation;
    }

    public void loadSceneDetails(int sceneId) {
        loadingLiveData.setValue(true);
        executorService.execute(() -> {
            try {
                // 获取剧照（根据 movieId 和 locationId 组合查询）
                Scene scene = repository.getSceneById(sceneId);
                if (scene != null) {
                    sceneLiveData.postValue(scene);
                    currentScene = scene;

                    // 获取电影信息
                    Movie movie = repository.getMovieById(scene.getMovieId());
                    movieLiveData.postValue(movie);
                    currentMovie = movie;

                    // 获取地点信息
                    Location location = repository.getLocationById(scene.getLocationId());
                    locationLiveData.postValue(location);
                    currentLocation = location;
                }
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