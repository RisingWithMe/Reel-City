package com.example.reelcitydemo1010.model;

public class Scene {
    private int sceneId;
    private int movieId;
    private int locationId;
    private String imageUrl;
    private String introduction;
    private String detailLocation; // 具体拍摄位置
    private double latitude;
    private double longitude;
    private String movie_name;
    private String location_name;


    public Scene(int sceneId, int movieId, int locationId, String imageUrl, String introduction,
                 String detailLocation, double latitude, double longitude) {
        this.sceneId = sceneId;
        this.movieId = movieId;
        this.locationId = locationId;
        this.imageUrl = imageUrl;
        this.introduction = introduction;
        this.detailLocation = detailLocation;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    // Getters

    public int getSceneId() { return sceneId; }
    public int getMovieId() { return movieId; }
    public int getLocationId() { return locationId; }
    public String getImageUrl() { return imageUrl; }
    public String getIntroduction() { return introduction; }
    public String getDetailLocation() { return detailLocation; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }

    public String getMovie_name() {return movie_name;}
    public String getLocation_name() {return location_name;}
    public void setMovie_name(String movie_name) {this.movie_name = movie_name;}
    public void setLocation_name(String location_name) {this.location_name = location_name;}
}