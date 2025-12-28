package com.example.reelcitydemo1010.model;

public class Location {
    private final int id;
    private final String sceneImageUrl;   //场景图片URL
    private final String locationName;    //场景名
    private final String introduction;    //场景介绍
    private final double latitude;        //纬度
    private final double longitude;       //经度

    public Location(int id, String sceneImageUrl, String locationName,
                    String introduction, double latitude, double longitude) {
        this.id = id;
        this.sceneImageUrl = sceneImageUrl;
        this.locationName = locationName;
        this.introduction = introduction;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    // Getter方法
    public int getId() { return id; }
    public String getSceneImageUrl() { return sceneImageUrl; }
    public String getLocationName() { return locationName; }
    public String getIntroduction() { return introduction; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
}
