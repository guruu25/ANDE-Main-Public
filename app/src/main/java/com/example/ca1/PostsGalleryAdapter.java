package com.example.ca1;

import android.content.Context;
import android.content.Intent;
import android.media.browse.MediaBrowser;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;
import java.util.Map;

public class PostsGalleryAdapter extends BaseAdapter {

    private Context context;
    private List<Map<String, Object>> recipeList;

    public PostsGalleryAdapter(Context context, List<Map<String, Object>> recipeList) {
        this.context = context;
        this.recipeList = recipeList;
    }

    @Override
    public int getCount() {
        return recipeList.size();
    }

    @Override
    public Object getItem(int position) {
        return recipeList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ImageView imageView;

        if (convertView == null) {
            imageView = new ImageView(context);
            imageView.setLayoutParams(new GridView.LayoutParams(200, 200)); // Set your desired size
            imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);

            final int finalPosition = position;

            // Set click listener for the ImageView
            imageView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Handle item click here
                    Map<String, Object> recipe = recipeList.get(finalPosition);

                    // Extract the recipe ID
                    String recipeId = (String) recipe.get("recipeId");

                    // Redirect to the recipe activity with the specific recipe ID
                    Intent intent = new Intent(context, RecipeCover.class);
                    intent.putExtra("recipeDocumentId", recipeId);
                    context.startActivity(intent);
                }
            });
        }
        else {
            imageView = (ImageView) convertView;
        }

        // Load image into the ImageView using a library like Glide
        Glide.with(context).load(recipeList.get(position).get("foodImg")).into(imageView);

        return imageView;
    }
}
