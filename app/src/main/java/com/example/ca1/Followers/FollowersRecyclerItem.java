package com.example.ca1.Followers;

public class FollowersRecyclerItem {

    private String name;
    private String recipePostsInfo;
    private int avatarResource; //Drawable Resource ID

    public FollowersRecyclerItem (String name, String recipePostsInfo, int avatarResource) {
        this.name = name;
        this.recipePostsInfo = recipePostsInfo;
        this.avatarResource = avatarResource;
    }

    // Getters
    public String getName() { return name; }
    public String getRecipePostsInfo() { return recipePostsInfo; }
    public int getAvatarResource() { return avatarResource; }
}
