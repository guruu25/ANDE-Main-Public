package com.example.ca1;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ca1.AddFood.RecycleViewActivity;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class AddCategory extends AppCompatActivity {

    private FirebaseFirestore firestore;
    private LinearLayout categoriesLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_category);

        firestore = FirebaseFirestore.getInstance();
        categoriesLayout = findViewById(R.id.categoriesLayout);

        // Load categories from Firestore
        loadCategories();

        // Set onClickListener for the submit button
        findViewById(R.id.submitButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Handle the selected categories
                List<String> selectedCategories = getSelectedCategories();
                Toast.makeText(AddCategory.this, "Selected Categories: " + selectedCategories, Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(AddCategory.this, AddInstructions.class);
                startActivity(intent);
            }
        });
    }

    private void loadCategories() {
        firestore.collection("categories")
                .get()
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // Handle the result
                        for (DocumentSnapshot document : task.getResult()) {
                            String categoryId = document.getId();
                            String categoryName = document.getString("cat_name");
                            addCheckBox(categoryId, categoryName);
                        }
                    } else {
                        // Handle errors
                        Toast.makeText(this, "Error loading categories", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void addCheckBox(String categoryId, String categoryName) {
        CheckBox checkBox = new CheckBox(this);
        checkBox.setTextColor(getResources().getColor(android.R.color.white));
        checkBox.setText(categoryName);
        checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    // If checkbox is checked, save the category ID to MyRecipePreferences
                    saveToSharedPreferences("selectedCategoryId", categoryId);
                }
            }
        });
        categoriesLayout.addView(checkBox);
    }

    private void saveToSharedPreferences(String key, String value) {
        // Save data to SharedPreferences
        SharedPreferences preferences = getSharedPreferences("MyRecipePreferences", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(key, value);
        editor.apply();
    }

    private List<String> getSelectedCategories() {
        List<String> selectedCategories = new ArrayList<>();
        int childCount = categoriesLayout.getChildCount();

        for (int i = 0; i < childCount; i++) {
            View view = categoriesLayout.getChildAt(i);
            if (view instanceof CheckBox) {
                CheckBox checkBox = (CheckBox) view;
                if (checkBox.isChecked()) {
                    selectedCategories.add(checkBox.getText().toString());
                }
            }
        }

        return selectedCategories;
    }
}
