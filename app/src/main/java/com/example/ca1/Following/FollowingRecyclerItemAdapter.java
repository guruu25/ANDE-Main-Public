package com.example.ca1.Following;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ca1.R;

import java.util.List;

public class FollowingRecyclerItemAdapter extends RecyclerView.Adapter<FollowingRecyclerItemAdapter.FollowingViewHolder> {

    private List<FollowingRecyclerItem> followingList;

    public FollowingRecyclerItemAdapter(List<FollowingRecyclerItem> followingList) {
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
        FollowingRecyclerItem followingRecyclerItem = followingList.get(position);
        holder.nameTextView.setText(followingRecyclerItem.getName());
        holder.recipePostsInfoTextView.setText(followingRecyclerItem.getRecipePostsInfo());
        holder.avatarImageView.setImageResource(followingRecyclerItem.getAvatarResource());
    }

    @Override
    public int getItemCount() {
        return followingList.size();
    }

    static class FollowingViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView;
        TextView recipePostsInfoTextView;
        ImageView avatarImageView;

        FollowingViewHolder(View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.txtFollowingName);
            recipePostsInfoTextView = itemView.findViewById(R.id.txtFollowingInfo);
            avatarImageView = itemView.findViewById(R.id.imgFollowingAvatar);
        }
    }
}
