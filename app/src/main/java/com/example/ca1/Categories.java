package com.example.ca1;


import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;

public class Categories extends AppCompatActivity implements View.OnClickListener {

    private RecyclerView mRecyclerView;
    private ArrayList<Category> mCategories = new ArrayList<>();
    private static final String TAG = Categories.class.getSimpleName();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_categories);
        ImageButton backBtnImg = findViewById(R.id.backBtn);

        backBtnImg.setOnClickListener(this);
        bindCategoriesData();
        setUIRef();
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();

        if (id == R.id.backBtn) {
            Intent i = new Intent(this, Homepage.class);
            startActivity(i);
        }

    }

    private void setUIRef() {
        mRecyclerView = findViewById(R.id.myCatList);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this, RecyclerView.VERTICAL, false);
        mRecyclerView.setLayoutManager(linearLayoutManager);

        CategoryAdapter categoryAdapter = new CategoryAdapter(mCategories, new CategoryAdapter.MyRecyclerViewItemClickListener() {
            @Override
            public void onItemClicked(Category category) {
                Toast.makeText(Categories.this, category.getName(), Toast.LENGTH_SHORT).show();
            }
        });

        mRecyclerView.setAdapter(categoryAdapter);
    }

    private FirebaseFirestore db = FirebaseFirestore.getInstance();

    private void bindCategoriesData() {
        // Clear the existing categories
        mCategories.clear();

        db.collection("categories").get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
            @Override
            public void onComplete(@NonNull Task<QuerySnapshot> task) {
                if (task.isSuccessful()) {
                    for (QueryDocumentSnapshot document : task.getResult()) {
                        String categoryName = document.getString("cat_name");
                        String docId = document.getId(); // Get the docId

                        // You will need to find a way to match category names to drawable resource IDs.
                        int imageResId = getImageResourceId(categoryName);
                        mCategories.add(new Category(categoryName, imageResId, docId));
                    }

                    // Create an instance of your CategoryAdapter
                    CategoryAdapter categoryAdapter = new CategoryAdapter(mCategories, new CategoryAdapter.MyRecyclerViewItemClickListener() {
                        @Override
                        public void onItemClicked(Category category) {
                            // When an item is clicked, start the Feed activity and pass the docId
                            Intent feedIntent = new Intent(Categories.this, Feed.class);
                            feedIntent.putExtra("categoryDocId", category.getDocId());
                            startActivity(feedIntent);
                        }
                    });

                    // Set the adapter for the RecyclerView
                    mRecyclerView.setAdapter(categoryAdapter);

                } else {
                    Log.w(TAG, "Error getting documents.", task.getException());
                }
            }
        });
    }


    // Make sure this method is defined in your class
    private int getImageResourceId(String categoryName) {
        if ("Italian".equals(categoryName)) {
            return R.drawable.italian_backgrnd;
        } else if ("Chinese".equals(categoryName)) {
            return R.drawable.chinese_backgrnd;
        } else if ("Mexican".equals(categoryName)) {
            return R.drawable.mexican_backgrnd;
        } else if ("Thai".equals(categoryName)) {
            return R.drawable.thai_backgrnd;
        } else if ("Korean".equals(categoryName)) {
            return R.drawable.korean_backgrnd;
        } else if ("Indian".equals(categoryName)) {
            return R.drawable.indian_backgrnd;
        } else if ("American".equals(categoryName)) {
            return R.drawable.american_backgrnd;
        } else if ("Malay".equals(categoryName)) {
            return R.drawable.malay_backgrnd;
        } else {
            return R.drawable.malay_backgrnd; // Default case or a default drawable resource ID
        }
    }


}
