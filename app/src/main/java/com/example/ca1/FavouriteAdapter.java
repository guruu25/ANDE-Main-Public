package com.example.ca1;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class FavouriteAdapter extends RecyclerView.Adapter<FavouriteAdapter.ViewHolder> {

    private List<Favourite> favouritesList;

    public FavouriteAdapter(List<Favourite> favouritesList) {
        this.favouritesList = favouritesList;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_favourites, parent, false);
        return new ViewHolder(view, favouritesList); // Pass favouritesList to ViewHolder
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Favourite favourite = favouritesList.get(position);
        holder.foodName.setText(favourite.getFoodName());
        holder.description.setText(favourite.getDescription());
        holder.categoryName.setText(favourite.getCategoryName());
        holder.avgRating.setText(String.valueOf(favourite.getAvgRating()));

        Glide.with(holder.itemView.getContext())
                .load(favourite.getFoodImg())
                .into(holder.foodImg);
    }

    @Override
    public int getItemCount() {
        return favouritesList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView foodName, description, avgRating, categoryName;
        ImageView foodImg;
        ImageButton deleteButton;
        List<Favourite> favouriteList; // Add this line
        CardView wishlistLayout;

        public ViewHolder(View itemView, List<Favourite> favouriteList) { // Modify this line
            super(itemView);
            this.favouriteList = favouriteList;

            foodName = itemView.findViewById(R.id.food_name);
            description = itemView.findViewById(R.id.description);
            avgRating = itemView.findViewById(R.id.avgRating);
            categoryName = itemView.findViewById(R.id.category);
            foodImg = itemView.findViewById(R.id.foodImg);
            deleteButton = itemView.findViewById(R.id.wishlistBtn);
            wishlistLayout = itemView.findViewById(R.id.wishlistLayout);
            deleteButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int position = getBindingAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        Favourite favourite = favouriteList.get(position);
                        ((Favourites) itemView.getContext()).removeRecipeFromWishlist(favourite.getSavedRecipeId());
                    }
                }
            });

            wishlistLayout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int position = getBindingAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        Favourite favourite = favouriteList.get(position);
                        Intent intent = new Intent(v.getContext(), RecipeCover.class);
                        intent.putExtra("recipeDocumentId", favourite.getSavedRecipeId());
                        v.getContext().startActivity(intent);
                    }
                }
            });


        }
    }
}
