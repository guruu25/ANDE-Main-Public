package com.example.ca1.Followers;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ca1.R;

import java.util.List;

public class FollowersRecyclerItemAdapter extends RecyclerView.Adapter<FollowersRecyclerItemAdapter.FollowersViewHolder> {

    private List<FollowersRecyclerItem> followersList;

    public FollowersRecyclerItemAdapter(List<FollowersRecyclerItem> followersList) {
        this.followersList = followersList;
    }

    @NonNull
    @Override
    public FollowersRecyclerItemAdapter.FollowersViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_followers, parent, false);
        return new FollowersRecyclerItemAdapter.FollowersViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FollowersRecyclerItemAdapter.FollowersViewHolder holder, int position) {
        FollowersRecyclerItem followersRecyclerItem = followersList.get(position);
        holder.nameTextView.setText(followersRecyclerItem.getName());
        holder.recipePostsInfoTextView.setText(followersRecyclerItem.getRecipePostsInfo());
        holder.avatarImageView.setImageResource(followersRecyclerItem.getAvatarResource());
    }

    @Override
    public int getItemCount() {
        return followersList.size();
    }

    static class FollowersViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView;
        TextView recipePostsInfoTextView;
        ImageView avatarImageView;

        FollowersViewHolder(View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.txtFollowersName);
            recipePostsInfoTextView = itemView.findViewById(R.id.txtFollowersInfo);
            avatarImageView = itemView.findViewById(R.id.imgFollowersAvatar);
        }
    }
}
