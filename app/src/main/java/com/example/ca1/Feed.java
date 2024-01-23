package com.example.ca1;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Filter;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;

public class Feed extends AppCompatActivity implements View.OnClickListener {
    private RecyclerView mRecyclerView;
    private ArrayList<Feeds> mFeeds = new ArrayList<>();
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private static final String TAG = Feed.class.getSimpleName();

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
        // Fetch the categoryDocId from the intent
        String categoryDocId = getIntent().getStringExtra("categoryDocId");

        if (categoryDocId == null) {
            // No categoryDocId was passed, fetch all recipes
            fetchRecipes(null);
        } else {
            // categoryDocId was passed, fetch recipes for this category
            fetchRecipes(categoryDocId);
        }
    }

    private void fetchRecipes(final String categoryDocId) {
        if (categoryDocId == null) {
            // Fetch all recipes if no categoryDocId is passed
            db.collection("recipes")
                    .get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            mFeeds.clear(); // Clear existing data
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                String documentId = document.getId();
                                String foodName = document.getString("title");
                                String imageUrl = document.getString("foodImg");
                                String description = document.getString("description");
                                Double avgRating = document.getDouble("rating");

                                // Extract category reference from recipes
                                DocumentReference categoryRef = (DocumentReference) document.get("category");

                                if (categoryRef != null) {
                                    // Fetch category name from categories using the reference
                                    categoryRef.get()
                                            .addOnSuccessListener(categorySnapshot -> {
                                                String categoryName = categorySnapshot.getString("cat_name");
                                                // Use the obtained categoryName for the Feeds object
                                                mFeeds.add(new Feeds(foodName, categoryName, avgRating, imageUrl, description,documentId));
                                                mRecyclerView.getAdapter().notifyDataSetChanged();
                                            })
                                            .addOnFailureListener(e -> {
                                                Log.e(TAG, "Error fetching category", e);
                                            });
                                }
                            }
                        } else {
                            Log.e(TAG, "Error getting documents.", task.getException());
                        }
                    });
        } else {
            // Fetch the category name from the categories collection using categoryDocId
            db.collection("categories").document(categoryDocId).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        String categoryName = documentSnapshot.getString("cat_name");
                        // Fetch recipes that match the category reference
                        db.collection("recipes")
                                .whereEqualTo("category", documentSnapshot.getReference())
                                .get()
                                .addOnCompleteListener(task -> processRecipeQueryResult(task, categoryName));
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error fetching category", e);
                    });
        }
    }


    private void processRecipeQueryResult(Task<QuerySnapshot> task, final String categoryName) {
        if (task.isSuccessful()) {
            mFeeds.clear(); // Clear existing data
            for (QueryDocumentSnapshot document : task.getResult()) {
                String documentId = document.getId();
                String foodName = document.getString("title");
                String imageUrl = document.getString("foodImg");
                String description = document.getString("description");
                Double avgRating = document.getDouble("rating");

                // Use the passed categoryName for the Feeds object
                mFeeds.add(new Feeds(foodName, categoryName, avgRating, imageUrl, description,documentId));
            }
            mRecyclerView.getAdapter().notifyDataSetChanged();
        } else {
            Log.e(TAG, "Error getting documents: ", task.getException());
        }
    }


}
