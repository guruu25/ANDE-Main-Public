package com.example.ca1.Following;

public class FollowingRecyclerItem {

    private String userId;
    private String name;
    private String recipePostsInfo;
    private String profilePictureUrl; //Drawable Resource ID

    public FollowingRecyclerItem (String userId, String name, String recipePostsInfo, String profilePicUrl) {
        this.userId = userId;
        this.name = name;
        this.recipePostsInfo = recipePostsInfo;
        this.profilePictureUrl = profilePicUrl;
    }

    // Getters
    public String getUserId() { return userId; }
    public String getName() { return name; }
    public String getRecipePostsInfo() { return recipePostsInfo; }
    public String getProfilePictureUrl() { return profilePictureUrl; }
}
