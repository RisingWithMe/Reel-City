package com.example.reelcitydemo1010.repository;

import android.content.Context;

import com.example.reelcitydemo1010.model.UserStats;
import com.example.reelcitydemo1010.model.DatabaseHelper;

public class UserProgressRepository {

    private final DatabaseHelper databaseHelper;

    public UserProgressRepository(Context context) {
        this.databaseHelper = new DatabaseHelper(context.getApplicationContext());
    }

    public UserStats getUserStats() {
        int checkIns = databaseHelper.getTotalCheckIns();
        int routesCreated = 0;
        int routesCollected = 0;
        return new UserStats(checkIns, routesCreated, routesCollected);
    }

    public boolean hasVisitedLocation(int locationId) {
        return databaseHelper.hasCheckIn(locationId);
    }

    public boolean markLocationVisited(int locationId) {
        return databaseHelper.addCheckIn(locationId);
    }

    public void incrementRoutesCollected() {
        // Placeholder for future implementation
    }

    public void incrementRoutesCreated() {
        // Placeholder for future implementation
    }
}
