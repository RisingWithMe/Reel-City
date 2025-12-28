package com.example.reelcitydemo1010;

import android.app.Application;

import com.amap.api.maps.MapsInitializer;
import com.example.reelcitydemo1010.Utils.DatabaseInitializer;

public class ReelCityApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        MapsInitializer.updatePrivacyShow(getApplicationContext(), true, true);
        MapsInitializer.updatePrivacyAgree(getApplicationContext(), true);
        DatabaseInitializer.ensureSeeded(this);
    }
}
