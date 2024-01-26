package com.example.ca1;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class Favourites extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FavouriteAdapter adapter;
    private List<Favourite> favouriteList;
    private SharedPreferences preferences;
    private static final String SHARED_PREFS_FILE = "AppPrefs";
    private static final String USER_DOCUMENT_ID_KEY = "UserDocId";
    private String userId;
    private FirebaseFirestore db;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favourites);
        preferences = getSharedPreferences(SHARED_PREFS_FILE, Context.MODE_PRIVATE);
        userId = preferences.getString(USER_DOCUMENT_ID_KEY, null);
        recyclerView = findViewById(R.id.favList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        favouriteList = new ArrayList<>();
        adapter = new FavouriteAdapter(favouriteList);
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        loadFavourites();
    }

    public void removeRecipeFromWishlist(String savedRecipeId) {


        CollectionReference wishlistRef = db.collection("users").document(userId).collection("wishlist");

        // Query the wishlist to find the document with the matching savedRecipe reference
        wishlistRef.whereEqualTo("savedRecipe", db.document("recipes/" + savedRecipeId))
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        // Delete the document from the wishlist
                        wishlistRef.document(document.getId()).delete()
                                .addOnSuccessListener(aVoid -> {
                                    // Successfully removed from the wishlist
                                    // Update your UI or RecyclerView as needed
                                    int positionToRemove = -1;
                                    for (int i = 0; i < favouriteList.size(); i++) {
                                        if (favouriteList.get(i).getSavedRecipeId().equals(savedRecipeId)) {
                                            positionToRemove = i;
                                            break;
                                        }
                                    }
                                    if (positionToRemove != -1) {
                                        favouriteList.remove(positionToRemove);
                                        adapter.notifyItemRemoved(positionToRemove);
                                    }
                                })
                                .addOnFailureListener(e -> {
                                    // Handle any errors here
                                    Log.e("RemoveFromWishlist", "Error removing from wishlist", e);
                                });
                    }
                })
                .addOnFailureListener(e -> {
                    // Handle any errors here
                    Log.e("RemoveFromWishlist", "Error querying wishlist", e);
                });
    }



    private void loadFavourites() {
        db.collection("users").document(userId).collection("wishlist")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (QueryDocumentSnapshot wishlistDoc : queryDocumentSnapshots) {
                        // Fetch the reference to savedRecipe
                        DocumentReference savedRecipeRef = wishlistDoc.getDocumentReference("savedRecipe");
                        String wishlistDocId = wishlistDoc.getId();
                        if (savedRecipeRef != null) {
                            fetchRecipeDetails(savedRecipeRef);
                        } else {
                            Log.e("Favourites", "savedRecipeRef is null for document " + wishlistDocId);
                        }
                    }
                })
                .addOnFailureListener(e -> Log.e("Favourites", "Error loading favourites", e));
    }


    private void fetchRecipeDetails(DocumentReference savedRecipeRef) {
        savedRecipeRef.get()
                .addOnSuccessListener(savedRecipeDoc -> {
                    Favourite favourite = new Favourite();
                    favourite.setFoodName(savedRecipeDoc.getString("title"));
                    favourite.setDescription(savedRecipeDoc.getString("description"));
                    favourite.setAvgRating(savedRecipeDoc.getDouble("rating"));
                    favourite.setFoodImg(savedRecipeDoc.getString("foodImg"));
                    favourite.setSavedRecipeId(savedRecipeRef.getId());


                    // Extract category reference from savedRecipe
                    DocumentReference categoryRef = (DocumentReference) savedRecipeDoc.get("category");

                    if (categoryRef != null) {
                        // Fetch category name from categories using the reference
                        categoryRef.get()
                                .addOnSuccessListener(categorySnapshot -> {
                                    favourite.setCategoryName(categorySnapshot.getString("cat_name"));
                                    favouriteList.add(favourite);
                                    adapter.notifyDataSetChanged();
                                })
                                .addOnFailureListener(e -> {
                                    Log.e("Favourites", "Error fetching category", e);
                                });
                    } else {
                        favouriteList.add(favourite);
                        adapter.notifyDataSetChanged();
                    }
                })
                .addOnFailureListener(e -> Log.e("Favourites", "Error loading recipe details", e));
    }


}
