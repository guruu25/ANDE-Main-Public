package com.example.ca1.Followers;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import com.example.ca1.MyProfile;
import com.example.ca1.R;

import java.util.ArrayList;
import java.util.List;

public class Followers extends AppCompatActivity implements View.OnClickListener {

    private RecyclerView followersRecyclerView;
    private FollowersRecyclerItemAdapter followersAdapter;
    private List<FollowersRecyclerItem> followersList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_followers);

        followersRecyclerView = findViewById(R.id.recyclerListFollowers);
        followersRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        followersList = new ArrayList<>();
        // Here you would normally fetch your notifications from a database or API
        followersList.add(new FollowersRecyclerItem("Abel Jones", "10 Posted Recipes", R.drawable.myprofileimg));
        followersList.add(new FollowersRecyclerItem("Branson Hawkins", "44 Posted Recipes", R.drawable.myprofileimg));
        followersList.add(new FollowersRecyclerItem("Cyrus Leonidas", "32 Posted Recipes", R.drawable.myprofileimg));
        followersList.add(new FollowersRecyclerItem("Abel Jones", "10 Posted Recipes", R.drawable.myprofileimg));
        followersList.add(new FollowersRecyclerItem("Branson Hawkins", "44 Posted Recipes", R.drawable.myprofileimg));
        followersList.add(new FollowersRecyclerItem("Cyrus Leonidas", "32 Posted Recipes", R.drawable.myprofileimg));
        followersList.add(new FollowersRecyclerItem("Abel Jones", "10 Posted Recipes", R.drawable.myprofileimg));
        followersList.add(new FollowersRecyclerItem("Branson Hawkins", "44 Posted Recipes", R.drawable.myprofileimg));
        followersList.add(new FollowersRecyclerItem("Cyrus Leonidas", "32 Posted Recipes", R.drawable.myprofileimg));
        followersList.add(new FollowersRecyclerItem("Abel Jones", "10 Posted Recipes", R.drawable.myprofileimg));
        followersList.add(new FollowersRecyclerItem("Branson Hawkins", "44 Posted Recipes", R.drawable.myprofileimg));
        followersList.add(new FollowersRecyclerItem("Cyrus Leonidas", "32 Posted Recipes", R.drawable.myprofileimg));


        followersAdapter = new FollowersRecyclerItemAdapter(followersList);
        followersRecyclerView.setAdapter(followersAdapter);
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btnFollowersBack) {
            Intent i = new Intent(this, MyProfile.class);
            startActivity(i);
        }
    }
}