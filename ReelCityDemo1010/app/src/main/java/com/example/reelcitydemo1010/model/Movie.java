package com.example.reelcitydemo1010.model;

public class Movie {
    private int id; //电影ID，作为主键
    private String posterUrl; //海报URL
    private int year;   // 年份
    private String description; //电影描述
    private String review; //电影评论
    private String title;    // 电影标题

    public Movie(int id, String title, String posterUrl, int year, String description, String review) {
        this.id = id;
        this.title = title;
        this.posterUrl = posterUrl;
        this.year = year;
        this.description = description;
        this.review = review;
    }

    // Getter方法（必须有，否则Adapter无法获取数据）
    public String getPosterUrl() { return posterUrl; }
    public int getYear(){ return year; }
    public int getId() { return id; }
    public String getDescription(){ return description; }
    public String getReview() { return review; }
    public String getTitle() { return title; }
}