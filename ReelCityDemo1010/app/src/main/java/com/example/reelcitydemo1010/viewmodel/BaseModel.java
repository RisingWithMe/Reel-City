package com.example.reelcitydemo1010.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.reelcitydemo1010.repository.BaseRepository;

public abstract class BaseModel extends AndroidViewModel {

    protected final BaseRepository repository;
    protected final MutableLiveData<Boolean> loadingLiveData = new MutableLiveData<>(false);
    protected final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    protected BaseModel(@NonNull Application application) {
        super(application);
        repository = new BaseRepository(application.getApplicationContext());
    }

    public LiveData<Boolean> getLoadingState() {
        return loadingLiveData;
    }

    public LiveData<String> getErrorState() {
        return errorLiveData;
    }
}
