package com.example.reelcitydemo1010.model;

public class UserStats {
    private final int checkInCount;
    private final int routesCreated;
    private final int routesCollected;

    public UserStats(int checkInCount, int routesCreated, int routesCollected) {
        this.checkInCount = checkInCount;
        this.routesCreated = routesCreated;
        this.routesCollected = routesCollected;
    }

    public int getCheckInCount() {
        return checkInCount;
    }

    public int getRoutesCreated() {
        return routesCreated;
    }

    public int getRoutesCollected() {
        return routesCollected;
    }
}
