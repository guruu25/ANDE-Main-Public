package com.example.ca1;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Filter;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class Feed extends AppCompatActivity implements View.OnClickListener {
    private RecyclerView mRecyclerView;
    private ArrayList<Feeds> mFeeds = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feed);

        ImageButton filterButton = findViewById(R.id.filter_btn);

        filterButton.setOnClickListener(this);

        bindFeedData();
        setUIRef();
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();

        if (id == R.id.filter_btn) {
            Intent i = new Intent(this, Filter.class);
            startActivity(i);
        }
    }

    private void setUIRef() {
        mRecyclerView = findViewById(R.id.recipeList);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this, RecyclerView.VERTICAL, false);
        mRecyclerView.setLayoutManager(linearLayoutManager);

        FeedAdapter feedAdapter = new FeedAdapter(mFeeds, new FeedAdapter.MyRecyclerViewItemClickListener() {
            @Override
            public void onItemClicked(Feeds feed) {
                Toast.makeText(Feed.this, feed.getFoodName(), Toast.LENGTH_SHORT).show();
            }
        });

        mRecyclerView.setAdapter(feedAdapter);
    }

    private void bindFeedData() {
        mFeeds.add(new Feeds("Chicken Salad", "Salad", 4.5, R.drawable.img_1, "Grilled Chicken and fresh salad"));
        mFeeds.add(new Feeds("Chicken Salad", "Salad", 4.5, R.drawable.img_1, "Grilled Chicken and fresh salad"));
        mFeeds.add(new Feeds("Chicken Salad", "Salad", 4.5, R.drawable.img_1, "Grilled Chicken and fresh salad"));
        mFeeds.add(new Feeds("Chicken Salad", "Salad", 4.5, R.drawable.img_1, "Grilled Chicken and fresh salad"));

    }
}