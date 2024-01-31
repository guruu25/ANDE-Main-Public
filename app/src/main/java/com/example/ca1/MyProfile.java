package com.example.ca1;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.GridView;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.example.ca1.Cart.addToCart;
import com.example.ca1.Followers.Followers;
import com.example.ca1.Following.Following;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MyProfile extends AppCompatActivity implements View.OnClickListener {

    String loggedInUserId;
    private SharedPreferences sharedPreferences;
    private static final String SHARED_PREFS_FILE = "AppPrefs";
    private static final String USER_DOCUMENT_ID_KEY = "UserDocId";
    ImageView imageViewProfilePic;
    TextView textViewUsername;
    TextView textViewEmail;
    TextView textViewReviewsCount;
    TextView textViewFollowersCount;
    TextView textViewFollowingCount;
    private GridView gridView;
    private PostsGalleryAdapter galleryAdapter;
    private FirebaseFirestore db;
    private DocumentReference loggedInUserRef;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_profile);

        textViewUsername = findViewById(R.id.textViewMyProfileName);
        textViewEmail = findViewById(R.id.textViewMyProfileEmail);
        imageViewProfilePic = findViewById(R.id.imageViewMyProfilePic);
        gridView = findViewById(R.id.gridViewPostsMyProfile);

        ImageButton wishlistPage = findViewById(R.id.wishlist_page);
        ImageButton homeButton = findViewById(R.id.home_btn);
        ImageButton postButton = findViewById(R.id.post_btn);
        ImageButton shoppingBtn = findViewById(R.id.shoppingList_btn);

        wishlistPage.setOnClickListener(this);
        homeButton.setOnClickListener(this);
        postButton.setOnClickListener(this);
        shoppingBtn.setOnClickListener(this);

        sharedPreferences = getSharedPreferences(SHARED_PREFS_FILE, Context.MODE_PRIVATE);
        loggedInUserId = sharedPreferences.getString(USER_DOCUMENT_ID_KEY, null);

        db = FirebaseFirestore.getInstance();

        loggedInUserRef = db.collection("users")
                .document(loggedInUserId);

        setUserName();
        setEmail();
        setProfilePic();
        setReviews();
        setFollowers();
        setFollowing();

        fetchGalleryDataAndDisplay();
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btnEditProfile) {
            Intent i = new Intent(this, editProfile.class);
            startActivity(i);
        }
        else if (v.getId() == R.id.btnSettings) {
            Intent i = new Intent(this, Settings.class);
            startActivity(i);
        }
        else if (v.getId() == R.id.linearLayoutMyProfileFollowers) {
            Intent i = new Intent(this, Followers.class);
            startActivity(i);
        }
        else if (v.getId() == R.id.linearLayoutMyProfileFollowing) {
            Intent i = new Intent(this, Following.class);
            startActivity(i);
        }
        else if (v.getId() == R.id.home_btn) {
            Intent i = new Intent(this, Homepage.class);
            startActivity(i);
        }
        else if (v.getId() == R.id.wishlist_page) {
            Intent i = new Intent(this, Favourites.class);
            startActivity(i);
        }
        else if (v.getId() == R.id.post_btn) {
            Intent i = new Intent(this, AddMyRecipe.class);
            startActivity(i);
        }
        else if (v.getId() == R.id.shoppingList_btn) {
            Intent i = new Intent(this, addToCart.class); // change
            startActivity(i);
        }
    }

    private void setUserName() {
        loggedInUserRef.get()
                .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot documentSnapshot) {
                        if (documentSnapshot.exists()) {
                            // The document exists
                            String username = documentSnapshot.getString("username");
                            // Display username in UI
                            textViewUsername.setText(username);

                        } else {
                            // The document does not exist
                            // Handle the case accordingly
                            // Display error in UI
                            textViewUsername.setText("Failed to load username.");
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        // Handle failures, such as network errors or permission issues
                        Log.d(String.valueOf(e), e.getCause() + ", " + e.getMessage() + ", " + e.getStackTrace());
                    }
                });
    }

    private void setEmail() {
        loggedInUserRef.get()
                .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot documentSnapshot) {
                        if (documentSnapshot.exists()) {
                            // The document exists
                            String email = documentSnapshot.getString("email");
                            // Display username in UI
                            textViewEmail.setText(email);

                        } else {
                            // The document does not exist
                            // Handle the case accordingly
                            // Display error in UI
                            textViewEmail.setText("Failed to load email.");
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        // Handle failures, such as network errors or permission issues
                        Log.d(String.valueOf(e), e.getCause() + ", " + e.getMessage() + ", " + e.getStackTrace());
                    }
                });
    }
    private void setProfilePic() {
        loggedInUserRef.get()
                .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot documentSnapshot) {
                        if (documentSnapshot.exists()) {
                            // The document exists
                            String profilePicUrl = documentSnapshot.getString("profilePicture");
                            // Load profile picture using Glide
                            Glide.with(imageViewProfilePic.getContext())
                                    .load(profilePicUrl)
                                    .into(imageViewProfilePic);

                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        // Handle failures, such as network errors or permission issues
                        Log.d(String.valueOf(e), e.getCause() + ", " + e.getMessage() + ", " + e.getStackTrace());
                    }
                });
    }

    private void setReviews() {

        // Reference to the 'reviews' collection
        CollectionReference reviewsCollection = db.collection("reviews");

        // Query to get reviews where the 'user' field is equal to '/users/<userId>'
        Query query = reviewsCollection.whereEqualTo("user", "/users/" + loggedInUserId);

        // Execute the query
        query.get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        // Get the count of reviews for the user
                        int reviewCount = queryDocumentSnapshots.size();

                        // Set Text with Review Count
                        textViewReviewsCount = findViewById(R.id.textView4);
                        textViewReviewsCount.setText(String.valueOf(reviewCount));
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        // Handle errors
                        textViewReviewsCount = findViewById(R.id.textView4);
                        textViewReviewsCount.setText("");
                    }
                });
    }

    private void setFollowers() {

        // Reference to the 'followers' sub-collection
        CollectionReference followersCollection = loggedInUserRef
                .collection("followers");

        // Query to get all documents in the 'followers' sub-collection
        followersCollection.get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        // Get the count of followers
                        int followerCount = queryDocumentSnapshots.size();

                        textViewFollowersCount = findViewById(R.id.textView6);
                        textViewFollowersCount.setText(String.valueOf(followerCount));
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        // Handle errors
                        textViewFollowersCount = findViewById(R.id.textView6);
                        textViewFollowersCount.setText("");
                    }
                });
    }

    private void setFollowing() {

        // Reference to the 'following' sub-collection
        CollectionReference followingCollection = loggedInUserRef
                .collection("following");

        // Query to get all documents in the 'followers' sub-collection
        followingCollection.get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        // Get the count of followers
                        int followingCount = queryDocumentSnapshots.size();

                        textViewFollowingCount = findViewById(R.id.textView8);
                        textViewFollowingCount.setText(String.valueOf(followingCount));
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        // Handle errors
                        textViewFollowingCount = findViewById(R.id.textView8);
                        textViewFollowingCount.setText("");
                    }
                });
    }

    private void fetchGalleryDataAndDisplay() {

        CollectionReference postsCollection = loggedInUserRef.collection("posts");

        // Fetch posts
        postsCollection.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                List<Map<String, Object>> recipeList = new ArrayList<>();

                for (QueryDocumentSnapshot postDocument : task.getResult()) {
                    Map<String, Object> post = postDocument.getData();
                    recipeList.add(post);
                }

                // Now, for each post, fetch the associated recipe and its image URL
                List<Map<String, Object>> finalRecipeList = new ArrayList<>();
                for (Map<String, Object> post : recipeList) {
                    DocumentReference recipeRef = (DocumentReference) post.get("postRef");
                    recipeRef.get().addOnCompleteListener(recipeTask -> {
                        if (recipeTask.isSuccessful()) {
                            Map<String, Object> recipe = recipeTask.getResult().getData();

                            // Add the document ID to the recipe data
                            recipe.put("recipeId", recipeTask.getResult().getId());

                            finalRecipeList.add(recipe);

                            // Update the adapter with the new data
                            PostsGalleryAdapter adapter = new PostsGalleryAdapter(this, finalRecipeList);
                            gridView.setAdapter(adapter);
                        } else {
                            // Handle errors fetching recipe
                        }
                    });
                }
            } else {
                // Handle errors fetching posts
            }
        });
    }
}