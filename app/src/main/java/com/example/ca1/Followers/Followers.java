package com.example.ca1.Followers;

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

public class Followers extends AppCompatActivity implements View.OnClickListener {

    private String loggedInUserId;
    private SharedPreferences sharedPreferences;
    private static final String SHARED_PREFS_FILE = "AppPrefs";
    private static final String USER_DOCUMENT_ID_KEY = "UserDocId";
    private RecyclerView followersRecyclerView;
    private FollowersAdapter followersAdapter;
    private List<FollowerRecyclerItem> followersList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_followers);

        followersRecyclerView = findViewById(R.id.recyclerListFollowers);

        sharedPreferences = getSharedPreferences(SHARED_PREFS_FILE, Context.MODE_PRIVATE);
        loggedInUserId = sharedPreferences.getString(USER_DOCUMENT_ID_KEY, null);

        followersList = new ArrayList<>();
        followersAdapter = new FollowersAdapter(this, loggedInUserId, followersList);

        fetchFollowersFromFirestore();

        followersRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        followersRecyclerView.setAdapter(followersAdapter);
    }

    public void fetchFollowersFromFirestore() {

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Reference to the 'users' collection
        CollectionReference usersCollection = db.collection("users");

        // Reference to the 'followers' sub-collection of the logged-in user
        CollectionReference followersCollection = usersCollection
                .document(loggedInUserId)
                .collection("followers");

        // Reference to the 'following' sub-collection of the logged-in user
        CollectionReference followingCollection = usersCollection
                .document(loggedInUserId)
                .collection("following");

        followersCollection.get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot followersSnapshot) {
                        for (QueryDocumentSnapshot followerDocument : followersSnapshot) {

                            // Get the follower user's ID directly
                            String followerUserId = followerDocument.getId();

                            // Now can use followerUserId to access details about the follower
                            DocumentReference followerRef = usersCollection.document(followerUserId);

                            // Now can access followerRef and get details about the follower
                            followerRef.get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                                @Override
                                public void onSuccess(DocumentSnapshot followerUserDocument) {
                                    // Access followerUserDocument and get details
                                    String followerUserId = followerUserDocument.getId();
                                    String followerName = followerUserDocument.getString("username");
                                    String followerProfilePictureUrl = followerUserDocument.getString("profilePicture");

                                    // Get the post count by fetching documents from the 'posts' sub-collection
                                    CollectionReference postsCollection = followerRef.collection("posts");
                                    postsCollection.get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                                        @Override
                                        public void onSuccess(QuerySnapshot postsSnapshot) {
                                            // Calculate post count
                                            int postCount = postsSnapshot.size();

                                            // Check if the follower is being followed by the logged-in user
                                            followingCollection.document(followerUserId).get()
                                                    .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                                                        @Override
                                                        public void onSuccess(DocumentSnapshot followingSnapshot) {

                                                            boolean isBeingFollowed = followingSnapshot.exists();
                                                            Log.d("GDAY", "isBeingFollowed: " + isBeingFollowed);

                                                            // Now you have the follower's userId, username, postCount, profilePictureUrl, and beingFollowed status
                                                            // Create a FollowerRecyclerItem and add it to the followersList
                                                            FollowerRecyclerItem followerItem = new FollowerRecyclerItem(followerUserId, followerName, postCount + " Posted Recipes", followerProfilePictureUrl, isBeingFollowed);
                                                            followersList.add(followerItem);

                                                            Log.d("HELLO - Followers", followerUserId + ", " + followerName + ", " + postCount + " posts, " + followerProfilePictureUrl + ", IsBeingFollowed? " + isBeingFollowed);

                                                            // Notify the adapter that the data has changed
                                                            followersAdapter.notifyDataSetChanged();
                                                        }
                                                    });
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
                        Log.d("HELLLOOO", "Followers: OnCreate, OnFailureListener");
                    }
                });
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btnFollowersBack) {
            Intent i = new Intent(this, MyProfile.class);
            startActivity(i);
        }
    }
}