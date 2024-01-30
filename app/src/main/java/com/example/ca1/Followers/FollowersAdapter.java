package com.example.ca1.Followers;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.ca1.R;
import com.example.ca1.profile;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FollowersAdapter extends RecyclerView.Adapter<FollowersAdapter.FollowersViewHolder> {

    private String loggedInUserId;
    private Context context;
    private List<FollowerRecyclerItem> followersList;

    public FollowersAdapter(Context context, String loggedInUserId, List<FollowerRecyclerItem> followersList) {
        this.context = context;
        this.loggedInUserId = loggedInUserId;
        this.followersList = followersList;
    }

    @NonNull
    @Override
    public FollowersViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_followers, parent, false);
        return new FollowersViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FollowersViewHolder holder, int position) {
        FollowerRecyclerItem currentFollowerItem = followersList.get(position);
        holder.nameTextView.setText(currentFollowerItem.getName());
        holder.recipePostsInfoTextView.setText(currentFollowerItem.getRecipePostsInfo());
        // Load the image using Glide
        Glide.with(holder.avatarImageView.getContext())
                .load(currentFollowerItem.getProfilePictureUrl())
                .into(holder.avatarImageView);

        // Set initial text based on follow/unfollow state
        updateButtonUI(holder.followButton, currentFollowerItem.isBeingFollowed());

        // Set click listener for the Follow/Unfollow button
        holder.followButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                toggleFollowStatus(holder.followButton, position, currentFollowerItem.getUserId());
            }
        });

        holder.followerCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) { redirectToUserProfile(currentFollowerItem.getUserId()); };
        });

        holder.followButton.setEnabled(true);
    }

    private void redirectToUserProfile(String userId) {
        Intent intent = new Intent(context, profile.class);
        intent.putExtra("userId", userId);
        context.startActivity(intent);
    }

    private void toggleFollowStatus(Button followButton, int position, String followerUserId) {

        // Check if the follower is being followed by the logged-in user
        FirebaseFirestore.getInstance()
                .collection("users")
                .document(loggedInUserId)
                .collection("following")
                .document(followerUserId).get()
                .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot documentSnapshot) {
                        boolean isBeingFollowed = documentSnapshot.exists();

                        if (isBeingFollowed) {
                            // User is being followed, unfollow
                            unfollowUser(followerUserId, followButton, position);
                        } else {
                            // User is not being followed, follow
                            followUser(followerUserId, followButton, position);
                        }
                    }
                });
    }

    private void followUser(String followerUserId, Button followButton, int position) {

        // Create a new document in the 'following' sub-collection of the logged-in user
        // Check if the follower is being followed by the logged-in user
        FirebaseFirestore.getInstance()
                .collection("users")
                .document(loggedInUserId)
                .collection("following")
                .document(followerUserId)
                .set(new HashMap<>())
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            // Follow operation successful

                            // Create a new document in the 'followers' sub-collection of the follower user
                            FirebaseFirestore.getInstance()
                                    .collection("users")
                                    .document(followerUserId)
                                    .collection("followers")
                                    .document(loggedInUserId)
                                    .set(new HashMap<>())  // Add a new document in the 'followers' sub-collection
                                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                                        @Override
                                        public void onSuccess(Void aVoid) {

                                            // Update UI and data for the logged-in user
                                            updateButtonUI(followButton, true);
                                            followersList.get(position).setBeingFollowed(true);
                                            notifyDataSetChanged();
                                        }
                                    })
                                    .addOnFailureListener(new OnFailureListener() {
                                        @Override
                                        public void onFailure(@NonNull Exception e) {
                                            // Handle the failure
                                        }
                                    });
                        } else {
                            // Handle the failure
                            Toast.makeText(context, "Failed to follow user", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void unfollowUser(String followerUserId, Button followButton, int position) {
        // Delete the document in the 'following' sub-collection of the
        // logged-in user document, using the followerUserId
        // Check if the follower is being followed by the logged-in user
        FirebaseFirestore.getInstance()
                .collection("users")
                .document(loggedInUserId)
                .collection("following")
                .document(followerUserId).delete()
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {

                        // Delete the document in the 'followers' sub-collection of the
                        // follower user document, using the loggedInUserId
                        FirebaseFirestore.getInstance()
                                .collection("users")
                                .document(followerUserId)
                                .collection("followers")
                                .document(loggedInUserId)
                                .delete()
                                .addOnSuccessListener(new OnSuccessListener<Void>() {
                                    @Override
                                    public void onSuccess(Void aVoid) {

                                        // Unfollow operation successful

                                        // Update 'follow/unfollow' button text to "Follow"
                                        updateButtonUI(followButton, false);
                                        followersList.get(position).setBeingFollowed(false); // Update data
                                        notifyDataSetChanged();
                                    }
                                })
                                .addOnFailureListener(new OnFailureListener() {
                                    @Override
                                    public void onFailure(@NonNull Exception e) {
                                        // Handle the failure
                                        Toast.makeText(context, "Failed to unfollow user", Toast.LENGTH_SHORT).show();
                                    }
                                });
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        // Handle the failure
                        Toast.makeText(context, "Failed to unfollow user", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void updateButtonUI(Button followButton, boolean beingFollowed) {
        // Set button text based on whether the user is being followed
        if (beingFollowed) {
            followButton.setText("Unfollow");
            int white = ContextCompat.getColor(context, R.color.white);
            followButton.setBackgroundTintList(ColorStateList.valueOf(white));
            followButton.setTextColor(ContextCompat.getColor(context, R.color.darkgrey));
        } else {
            followButton.setText("Follow");
            int veryDarkGrey = ContextCompat.getColor(context, R.color.verydarkgrey);
            followButton.setBackgroundTintList(ColorStateList.valueOf(veryDarkGrey));
            followButton.setTextColor(ContextCompat.getColor(context, R.color.white));
        }
    }

    @Override
    public int getItemCount() {
        return followersList.size();
    }

    static class FollowersViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView;
        TextView recipePostsInfoTextView;
        ImageView avatarImageView;
        Button followButton;
        LinearLayout followerCard;

        FollowersViewHolder(View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.txtFollowersName);
            recipePostsInfoTextView = itemView.findViewById(R.id.txtFollowersInfo);
            avatarImageView = itemView.findViewById(R.id.imgFollowersAvatar);
            followButton = itemView.findViewById(R.id.btnFollowFollowers);
            followerCard = itemView.findViewById(R.id.linearLayoutFollowerItem);
        }
    }
}
