package com.example.ca1.Cart;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ca1.R;

import java.util.List;

public class CartRecyclerItemArrayAdapter extends RecyclerView.Adapter<CartRecyclerItemArrayAdapter.MyViewHolder> {

    private List<CartRecyclerItem> mItems;
    private MyRecyclerViewItemClickListener mItemClickListener;

    public CartRecyclerItemArrayAdapter(List<CartRecyclerItem> items, MyRecyclerViewItemClickListener itemClickListener) {
        this.mItems = items;
        this.mItemClickListener = itemClickListener;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate RecyclerView row
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_recycleritem, parent, false);

        // Create View Holder
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        // Set Food Name
        holder.textViewName.setText(mItems.get(position).getFoodName());

        // Set Click Listener
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mItemClickListener.onItemClicked(mItems.get(holder.getAdapterPosition()));
            }
        });
    }

    @Override
    public int getItemCount() {
        return mItems.size();
    }

    // RecyclerView View Holder
    static class MyViewHolder extends RecyclerView.ViewHolder {
        private TextView textViewName;

        MyViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewName = itemView.findViewById(R.id.foodName);
        }
    }

    // RecyclerView Click Listener
    public interface MyRecyclerViewItemClickListener {
        void onItemClicked(CartRecyclerItem item);
    }
}
