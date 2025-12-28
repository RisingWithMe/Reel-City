package com.example.reelcitydemo1010.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.reelcitydemo1010.model.Movie;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SearchViewModel extends BaseModel {

    private final MutableLiveData<List<Movie>> searchResults =
            new MutableLiveData<>(Collections.emptyList());
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    public SearchViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<List<Movie>> getSearchResults() {
        return searchResults;
    }

    public void searchMovies(String keyword) {
        final String query = keyword == null ? "" : keyword.trim();
        if (query.isEmpty()) {
            searchResults.setValue(Collections.emptyList());
            errorLiveData.setValue(null);
            return;
        }

        loadingLiveData.setValue(true);
        executorService.execute(() -> {
            try {
                List<Movie> movies = repository.searchMovies(query);
                searchResults.postValue(movies);
                errorLiveData.postValue(null);
            } catch (Exception e) {
                errorLiveData.postValue(e.getMessage());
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
