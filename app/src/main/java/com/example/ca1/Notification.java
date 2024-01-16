package com.example.ca1;


public class Notification {
    private String title;
    private String content;
    private String time;
    private int avatarResource; // This could be a drawable resource ID.

    public Notification(String title, String content, String time, int avatarResource) {
        this.title = title;
        this.content = content;
        this.time = time;
        this.avatarResource = avatarResource;
    }

    // Getters
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public String getTime() { return time; }
    public int getAvatarResource() { return avatarResource; }
}

