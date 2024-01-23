package com.example.ca1;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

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

        // Set the click listener to redirect to the RecipeCover activity
        holder.itemView.setOnClickListener(v -> {
            // Start RecipeCover Activity and pass the recipe document ID
            Intent intent = new Intent(v.getContext(), RecipeCover.class);
            intent.putExtra("recipeDocumentId", feed.getDocumentId());
            v.getContext().startActivity(intent);
        });

        // Set the data on the views
        holder.textViewFoodName.setText(feed.getFoodName());
        holder.textViewCategory.setText(feed.getCategory());
        holder.textViewDescription.setText(feed.getDescription());

        // Use Glide to load the image from the URL into the ImageView
        Glide.with(holder.itemView.getContext())
                .load(feed.getImageUrl())
                .into(holder.imageViewFood);

        holder.textViewAvgRating.setText(String.valueOf(feed.getAvgRating()));
        // If using star icon, uncomment the following line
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

        }
    }

    public interface MyRecyclerViewItemClickListener {
        void onItemClicked(Feeds feed);
    }
}
