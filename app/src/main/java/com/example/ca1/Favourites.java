package com.example.ca1;


import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;

import java.util.ArrayList;
import java.util.List;

public class Favourites extends AppCompatActivity {
    private RecyclerView recyclerView;
    private FavouriteAdapter adapter;
    private List<Favourite> favouriteList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favourites); // replace with your actual layout file

        recyclerView = findViewById(R.id.favList);
        favouriteList = new ArrayList<>();
        adapter = new FavouriteAdapter(favouriteList);

        // Set LayoutManager
        RecyclerView.LayoutManager layoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(layoutManager);

        // Populate the list with your data
        populateFavouriteList();

        recyclerView.setAdapter(adapter);
    }

    private void populateFavouriteList() {
        // Here you add items to your list, example:
        favouriteList.add(new Favourite("Salad", "A fresh salad with tomatoes and lettuce", "Salad", 4.2, R.drawable.img_1));
        // Add more items...
    }
}