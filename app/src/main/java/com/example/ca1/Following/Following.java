package com.example.ca1.Following;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import com.example.ca1.MyProfile;
import com.example.ca1.R;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class Following extends AppCompatActivity implements View.OnClickListener {

    private String loggedInUserId;
    private SharedPreferences sharedPreferences;
    private static final String SHARED_PREFS_FILE = "AppPrefs";
    private static final String USER_DOCUMENT_ID_KEY = "UserDocId";
    private RecyclerView followingRecyclerView;
    private FollowingAdapter followingAdapter;
    private List<FollowingRecyclerItem> followingList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_following);

        followingRecyclerView = findViewById(R.id.recyclerListFollowing);

        sharedPreferences = getSharedPreferences(SHARED_PREFS_FILE, Context.MODE_PRIVATE);
        loggedInUserId = sharedPreferences.getString(USER_DOCUMENT_ID_KEY, null);

        followingList = new ArrayList<>();
        followingAdapter = new FollowingAdapter(this, loggedInUserId, followingList);

        fetchFollowingUsersFromFirestore();

        followingRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        followingRecyclerView.setAdapter(followingAdapter);
    }

    public void fetchFollowingUsersFromFirestore() {

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Reference to the 'users' collection
        CollectionReference usersCollection = db.collection("users");

        // Reference to the 'following' sub-collection of the specified user
        CollectionReference followingCollection = usersCollection
                .document(loggedInUserId)
                .collection("following");

        followingCollection.get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot followingSnapshot) {
                        // For every user listed in 'following'
                        for (QueryDocumentSnapshot followingDocument : followingSnapshot) {

                            // Get the follower user's ID directly
                            String followingUserId = followingDocument.getId();

                            // Now can use followerUserId to access details about the follower
                            DocumentReference followingRef = usersCollection.document(followingUserId);

                            // Now you can access 'followingRef' and get details about the user being followed
                            followingRef.get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                                @Override
                                public void onSuccess(DocumentSnapshot followingUserDocument) {
                                    // Access followingUserDocument and get details
                                    String followingUserId = followingUserDocument.getId();
                                    String followingName = followingUserDocument.getString("username");
                                    String followingProfilePictureUrl = followingUserDocument.getString("profilePicture");

                                    // Get the post count by fetching documents from the 'posts' sub-collection
                                    CollectionReference postsCollection = followingRef.collection("posts");
                                    postsCollection.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                                        @Override
                                        public void onSuccess(QuerySnapshot postsSnapshot) {
                                            // Calculate post count
                                            int postCount = postsSnapshot.size();

                                            // Now you have username, profilePictureUrl, and postCount
                                            // Populate your RecyclerView
                                            followingList.add(new FollowingRecyclerItem(followingUserId, followingName, postCount + " Posted Recipes", followingProfilePictureUrl));

                                            Log.d("HELLO - Following", followingUserId + ", " + followingName + ", " + postCount + " posts, " + followingProfilePictureUrl);

                                            // Notify the adapter that the data has changed
                                            followingAdapter.notifyDataSetChanged();
                                        }
                                    });
                                }
                            });
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        // Handle errors
                        Log.d("HELLO", "Following: OnCreate, OnFailureListener");
                    }
                });
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btnFollowingBack) {
            Intent i = new Intent(this, MyProfile.class);
            startActivity(i);
        }
    }
}