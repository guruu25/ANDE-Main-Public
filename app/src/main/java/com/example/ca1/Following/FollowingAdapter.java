package com.example.ca1.Following;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.ca1.R;
import com.example.ca1.profile;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class FollowingAdapter extends RecyclerView.Adapter<FollowingAdapter.FollowingViewHolder> {

    private Context context;
    private String loggedInUserId;
    private List<FollowingRecyclerItem> followingList;
    private FirebaseFirestore db = FirebaseFirestore.getInstance();

    private DocumentReference loggedInUserRef;

    public FollowingAdapter(Context context, String loggedInUserId, List<FollowingRecyclerItem> followingList) {
        this.context = context;
        this.loggedInUserId = loggedInUserId;
        this.followingList = followingList;
    }

    @NonNull
    @Override
    public FollowingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_following, parent, false);
        return new FollowingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FollowingViewHolder holder, int position) {
        FollowingRecyclerItem currentFollowingItem = followingList.get(position);

        holder.nameTextView.setText(currentFollowingItem.getName());
        holder.recipePostsInfoTextView.setText(currentFollowingItem.getRecipePostsInfo());
        // Load the image using Glide
        Glide.with(holder.avatarImageView.getContext())
                .load(currentFollowingItem.getProfilePictureUrl())
                .into(holder.avatarImageView);

        holder.unfollowButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                unfollowUser(currentFollowingItem.getUserId(), holder);
            }
        });

        holder.followingCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) { redirectToUserProfile(currentFollowingItem.getUserId()); };
        });

        holder.unfollowButton.setEnabled(true);
    }

    private void redirectToUserProfile(String userId) {
        Intent intent = new Intent(context, profile.class);
        intent.putExtra("userId", userId);
        context.startActivity(intent);
    }

    private void unfollowUser(String followedUserId, RecyclerView.ViewHolder holder) {
        FirebaseFirestore
                .getInstance()
                .collection("users")
                .document(loggedInUserId)
                .collection("following")
                .document(followedUserId)
                .delete()
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {

                        // Delete the document in the 'followers' sub-collection of the
                        // follower user document, using the loggedInUserId
                        FirebaseFirestore.getInstance()
                                .collection("users")
                                .document(followedUserId)
                                .collection("followers")
                                .document(loggedInUserId)
                                .delete()
                                .addOnSuccessListener(new OnSuccessListener<Void>() {
                                    @Override
                                    public void onSuccess(Void aVoid) {

                                        // Unfollow operation successful

                                        // Update UI after unfollowing
                                        int currentPosition = holder.getBindingAdapterPosition();
                                        followingList.remove(currentPosition);
                                        notifyItemRemoved(currentPosition);
                                        notifyItemRangeChanged(currentPosition, followingList.size());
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

    @Override
    public int getItemCount() {
        return followingList.size();
    }

    static class FollowingViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView;
        TextView recipePostsInfoTextView;
        ImageView avatarImageView;
        Button unfollowButton;
        LinearLayout followingCard;

        FollowingViewHolder(View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.txtFollowingName);
            recipePostsInfoTextView = itemView.findViewById(R.id.txtFollowingInfo);
            avatarImageView = itemView.findViewById(R.id.imgFollowingAvatar);
            unfollowButton = itemView.findViewById(R.id.btnUnfollowFollowing);
            followingCard = itemView.findViewById(R.id.linearLayoutFollowingItem);
        }
    }
}
