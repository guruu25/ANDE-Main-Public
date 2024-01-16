package com.example.ca1;


import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import java.util.ArrayList;

public class Categories extends AppCompatActivity implements View.OnClickListener {

    private RecyclerView mRecyclerView;
    private ArrayList<Category> mCategories = new ArrayList<>();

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
        int id=v.getId();

        if(id==R.id.backBtn){
            Intent i = new Intent(this, SplashScreen.class);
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

    private void bindCategoriesData() {
        mCategories.add(new Category("Italian", R.drawable.italian_backgrnd));
        mCategories.add(new Category("Chinese", R.drawable.chinese_backgrnd));
        mCategories.add(new Category("Mexican", R.drawable.mexican_backgrnd));
        mCategories.add(new Category("Thai", R.drawable.thai_backgrnd));
        mCategories.add(new Category("Korean", R.drawable.korean_backgrnd));
        mCategories.add(new Category("Indian", R.drawable.indian_backgrnd));
        mCategories.add(new Category("American", R.drawable.american_backgrnd));
        mCategories.add(new Category("Malay", R.drawable.malay_backgrnd));


    }
}