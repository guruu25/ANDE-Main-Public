package com.example.ca1.Followers;

public class FollowerRecyclerItem {

    private String userId;
    private String name;
    private String recipePostsInfo;
    private String profilePictureUrl; //URL from FireStore
    private boolean beingFollowed;  // To track follow state

    public FollowerRecyclerItem(String userId, String name, String recipePostsInfo, String profilePictureUrl, boolean beingFollowed) {
        this.userId = userId;
        this.name = name;
        this.recipePostsInfo = recipePostsInfo;
        this.profilePictureUrl = profilePictureUrl;
        this.beingFollowed = beingFollowed;
    }

    // Getters
    public String getUserId() { return userId; }
    public String getName() { return name; }
    public String getRecipePostsInfo() { return recipePostsInfo; }
    public String getProfilePictureUrl() { return profilePictureUrl; }
    public boolean isBeingFollowed() { return beingFollowed; }

    public void setBeingFollowed(boolean beingFollowed) {
        this.beingFollowed = beingFollowed;
    }
}
