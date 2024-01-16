package com.example.ca1;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class FeedAdapter extends RecyclerView.Adapter<FeedAdapter.FeedViewHolder> {
    private ArrayList<Feeds> mFeeds;
    private MyRecyclerViewItemClickListener mItemClickListener;

    public FeedAdapter(ArrayList<Feeds> feeds, MyRecyclerViewItemClickListener itemClickListener) {
        this.mFeeds = feeds;
        this.mItemClickListener = itemClickListener;
    }

    @NonNull
    @Override
    public FeedViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_feeds, parent, false);
        return new FeedViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FeedViewHolder holder, int position) {
        final Feeds feed = mFeeds.get(position);

        holder.itemView.setOnClickListener(v -> mItemClickListener.onItemClicked(feed));

        holder.textViewFoodName.setText(feed.getFoodName());
        holder.textViewCategory.setText(feed.getCategory());
        holder.textViewDescription.setText(feed.getDescription());
        holder.imageViewFood.setImageResource(feed.getFoodImageResId());
        holder.textViewAvgRating.setText(String.valueOf(feed.getAvgRating()));
        // Set star icon if applicable
        // holder.imageViewStar.setImageResource(R.drawable.ic_star_icon);
    }

    @Override
    public int getItemCount() {
        return mFeeds.size();
    }

    static class FeedViewHolder extends RecyclerView.ViewHolder {
        private TextView textViewFoodName;
        private TextView textViewCategory;
        private TextView textViewDescription;
        private ImageView imageViewFood;
        private TextView textViewAvgRating;
        // private ImageView imageViewStar; // Uncomment if using

        FeedViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewFoodName = itemView.findViewById(R.id.food_name);
            textViewCategory = itemView.findViewById(R.id.category);
            textViewDescription = itemView.findViewById(R.id.description);
            imageViewFood = itemView.findViewById(R.id.foodImg);
            textViewAvgRating = itemView.findViewById(R.id.avgRating);
            // imageViewStar = itemView.findViewById(R.id.star_icon); // Uncomment if using
        }
    }

    public interface MyRecyclerViewItemClickListener {
        void onItemClicked(Feeds feed);
    }
}
