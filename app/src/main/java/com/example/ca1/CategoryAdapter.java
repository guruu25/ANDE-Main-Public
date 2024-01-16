package com.example.ca1;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {
    private ArrayList<Category> mCategories;
    private MyRecyclerViewItemClickListener mItemClickListener;

    public CategoryAdapter(ArrayList<Category> categories, MyRecyclerViewItemClickListener itemClickListener) {
        this.mCategories = categories;
        this.mItemClickListener = itemClickListener;
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category, parent, false);
        final CategoryViewHolder categoryViewHolder = new CategoryViewHolder(view);

        categoryViewHolder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mItemClickListener.onItemClicked(mCategories.get(categoryViewHolder.getLayoutPosition()));
            }
        });

        return categoryViewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        Category category = mCategories.get(position);
        holder.textViewName.setText(category.getName());
        holder.imageViewBackground.setImageResource(category.getImageResId()); // Set the image
    }

    @Override
    public int getItemCount() {
        return mCategories.size();
    }

    class CategoryViewHolder extends RecyclerView.ViewHolder {
        private TextView textViewName;
        private ImageView imageViewBackground; // ImageView for the background

        CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewName = itemView.findViewById(R.id.textViewCategory);
            imageViewBackground = itemView.findViewById(R.id.imageViewBackground); // Link the ImageView
        }
    }

    public interface MyRecyclerViewItemClickListener {
        void onItemClicked(Category category);
    }
}
