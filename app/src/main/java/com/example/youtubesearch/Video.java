package com.example.youtubesearch;

public class Video {
    public final String title, description, publishedAt, channelTitle, thumbnailUrl;

    public Video(String title, String description, String publishedAt, String channelTitle, String thumbnailUrl) {
        this.title = title;
        this.description = description;
        this.publishedAt = publishedAt;
        this.channelTitle = channelTitle;
        this.thumbnailUrl = thumbnailUrl;
    }
}
