package com.example.ca1;


import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class FavouriteAdapter extends RecyclerView.Adapter<FavouriteAdapter.ViewHolder> {

    private List<Favourite> favouritesList;

    // Constructor
    public FavouriteAdapter(List<Favourite> favouritesList) {
        this.favouritesList = favouritesList;
    }

    // Create new views (invoked by the layout manager)
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_favourites, parent, false);
        return new ViewHolder(itemView);
    }

    // Replace the contents of a view (invoked by the layout manager)
    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Favourite favourite = favouritesList.get(position);
        holder.foodName.setText(favourite.getFoodName());
        holder.description.setText(favourite.getDescription());
        holder.category.setText(favourite.getCategory());
        holder.avgRating.setText(String.valueOf(favourite.getAvgRating()));
        holder.foodImg.setImageResource(favourite.getFoodImage());
    }

    // Return the size of your dataset (invoked by the layout manager)
    @Override
    public int getItemCount() {
        return favouritesList.size();
    }

    // Provide a reference to the views for each data item
    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView foodName, description, category, avgRating;
        public ImageView foodImg;

        public ViewHolder(View itemView) {
            super(itemView);
            foodName = itemView.findViewById(R.id.food_name);
            description = itemView.findViewById(R.id.description);
            category = itemView.findViewById(R.id.category);
            avgRating = itemView.findViewById(R.id.avgRating);
            foodImg = itemView.findViewById(R.id.foodImg);
        }
    }
}
