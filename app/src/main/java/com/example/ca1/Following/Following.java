package com.example.ca1.Following;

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

public class Following extends AppCompatActivity implements View.OnClickListener {

    private RecyclerView followingRecyclerView;
    private FollowingRecyclerItemAdapter followingAdapter;
    private List<FollowingRecyclerItem> followingList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_following);

        followingRecyclerView = findViewById(R.id.recyclerListFollowing);
        followingRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        followingList = new ArrayList<>();
        // Here you would normally fetch your notifications from a database or API
        followingList.add(new FollowingRecyclerItem("Abel Jones", "10 Posted Recipes", R.drawable.myprofileimg));
        followingList.add(new FollowingRecyclerItem("Branson Hawkins", "44 Posted Recipes", R.drawable.myprofileimg));
        followingList.add(new FollowingRecyclerItem("Cyrus Leonidas", "32 Posted Recipes", R.drawable.myprofileimg));
        followingList.add(new FollowingRecyclerItem("Abel Jones", "10 Posted Recipes", R.drawable.myprofileimg));
        followingList.add(new FollowingRecyclerItem("Branson Hawkins", "44 Posted Recipes", R.drawable.myprofileimg));
        followingList.add(new FollowingRecyclerItem("Cyrus Leonidas", "32 Posted Recipes", R.drawable.myprofileimg));
        followingList.add(new FollowingRecyclerItem("Abel Jones", "10 Posted Recipes", R.drawable.myprofileimg));
        followingList.add(new FollowingRecyclerItem("Branson Hawkins", "44 Posted Recipes", R.drawable.myprofileimg));
        followingList.add(new FollowingRecyclerItem("Cyrus Leonidas", "32 Posted Recipes", R.drawable.myprofileimg));
        followingList.add(new FollowingRecyclerItem("Abel Jones", "10 Posted Recipes", R.drawable.myprofileimg));
        followingList.add(new FollowingRecyclerItem("Branson Hawkins", "44 Posted Recipes", R.drawable.myprofileimg));
        followingList.add(new FollowingRecyclerItem("Cyrus Leonidas", "32 Posted Recipes", R.drawable.myprofileimg));


        followingAdapter = new FollowingRecyclerItemAdapter(followingList);
        followingRecyclerView.setAdapter(followingAdapter);
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btnFollowingBack) {
            Intent i = new Intent(this, MyProfile.class);
            startActivity(i);
        }
    }
}