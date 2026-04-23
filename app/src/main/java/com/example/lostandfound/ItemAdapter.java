package com.example.lostandfound;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.ItemViewHolder> {

    //Create a field for a list of stored items
    private List<Item> itemList;
    //Create a field for the listener
    private OnItemClickListener listener;
    //Return the item when clicked
    public interface OnItemClickListener {
        void onItemClick(Item item);
    }
    //Construct the adapter with a list of items and the onclick listener
    public ItemAdapter(List<Item> itemList, OnItemClickListener listener) {
        this.itemList = itemList;
        this.listener = listener;
    }

    public static class ItemViewHolder extends RecyclerView.ViewHolder {
        //Create the field for the textview for the simple list
        TextView textView;

        public ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            //Get the reference to the view
            textView = itemView.findViewById(android.R.id.text1);
        }

        //Set the listener and the onclick listener of each item
        public void bind(Item item, OnItemClickListener listener) {
            textView.setText(item.GetLostOrFound() + " " + item.GetName());
            itemView.setOnClickListener(v -> listener.onItemClick(item));
        }
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_1, parent, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        holder.bind(itemList.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    //Update the list
    public void updateList(List<Item> newList) {
        itemList = newList;
        notifyDataSetChanged();
    }
}