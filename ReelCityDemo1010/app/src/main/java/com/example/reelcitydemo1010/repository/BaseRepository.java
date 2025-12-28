package com.example.reelcitydemo1010.repository;

import android.content.Context;

import com.example.reelcitydemo1010.model.DatabaseHelper;
import com.example.reelcitydemo1010.model.Location;
import com.example.reelcitydemo1010.model.Movie;
import com.example.reelcitydemo1010.model.Scene;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class BaseRepository {

    private final DatabaseHelper databaseHelper;

    public BaseRepository(Context context) {
        Context appContext = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        this.databaseHelper = new DatabaseHelper(appContext);
    }

    public List<Movie> getAllMovies() {
        return databaseHelper.getAllMovies();
    }

    public List<Location> getAllLocations() {
        return databaseHelper.getAllLocations();
    }

    public Movie getMovieById(int movieId) {
        return databaseHelper.getMovieById(movieId);
    }
    public Location getLocationById(int locationId) { return databaseHelper.getLocationById(locationId); }
    public Scene getSceneById(int sceneId) { return databaseHelper.getSceneById(sceneId); }

    public List<Location> getLocationsByMovie(int movieId) {
        return databaseHelper.getLocationsByMovieId(movieId);
    }



    // 添加新方法：获取与地点相关的电影
    public List<Movie> getMoviesByLocation(int locationId) {
        return databaseHelper.getMoviesByLocationId(locationId);
    }

    // 添加新方法：获取与地点相关的剧照
    public List<Scene> getScenesByLocation(int locationId) {
        List<Scene> allScenes = databaseHelper.getAllScenes();
        List<Scene> locationScenes = new ArrayList<>();

        for (Scene scene : allScenes) {
            if (scene.getLocationId() == locationId) {
                locationScenes.add(scene);
            }
        }

        return locationScenes;
    }

    public List<Movie> searchMovies(String keyword) {
        if (keyword == null) {
            return new ArrayList<>();
        }
        String trimmedKeyword = keyword.trim();
        if (trimmedKeyword.isEmpty()) {
            return new ArrayList<>();
        }

        List<Integer> movieMatches = databaseHelper.getMovieIdsByMovieName(trimmedKeyword);
        List<Integer> locationMatches = databaseHelper.getMovieIdsByLocationName(trimmedKeyword);
        Set<Integer> mergedIds = new LinkedHashSet<>();
        mergedIds.addAll(movieMatches);
        mergedIds.addAll(locationMatches);
        if (mergedIds.isEmpty()) {
            return new ArrayList<>();
        }

        return databaseHelper.getMoviesByIds(new ArrayList<>(mergedIds));
    }

    public List<Scene> getScenesByMovieId(int movieId) {
        return databaseHelper.getScenesByMovieId(movieId);
    }

//    public Scene getSceneByMovieAndLocation(int movieId, int locationId) {
//        return databaseHelper.getSceneByMovieAndLocation(movieId, locationId);
//    }

    public List<Scene> getAllScenes() {
        return databaseHelper.getAllScenes();
    }
}