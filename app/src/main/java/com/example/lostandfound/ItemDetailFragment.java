package com.example.lostandfound;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.room.Room;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;


public class ItemDetailFragment extends Fragment {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        //Get the view
        View view = inflater.inflate(R.layout.fragment_item_detail, container, false);

        //Get the id from the preferences for which item we are inspecting
        SharedPreferences sharedPreferences = requireContext().getSharedPreferences("session", Context.MODE_PRIVATE);
        Integer id = sharedPreferences.getInt("item", -1);

        //Get the item we're inspecting from the db
        AppDatabase db = Room.databaseBuilder(getContext(), AppDatabase.class, "item-database").allowMainThreadQueries().build();
        Item item = db.itemDao().getItemById(id);

        //Get the ui fields
        TextView nameTextView = view.findViewById(R.id.nameTextView);
        TextView phoneTextView = view.findViewById(R.id.phoneTextView);
        TextView descriptionTextView = view.findViewById(R.id.descriptionTextView);
        TextView dateTextView = view.findViewById(R.id.dateTextView);
        TextView locationTextView = view.findViewById(R.id.locationTextView);
        ImageView imageView = view.findViewById(R.id.imageView);

        //Set the UI fields to the item's info
        nameTextView.setText(item.GetLostOrFound() +" "+ item.GetName());
        phoneTextView.setText(item.phone);
        descriptionTextView.setText(item.description);
        dateTextView.setText(item.date);
        locationTextView.setText(item.latitude.toString() + ", " + item.longitude.toString());
        imageView.setImageURI(Uri.parse(item.imageUri));

        //Set the on click listener of the remove button to delete the item
        Button removeButton = view.findViewById(R.id.removeButton);
        removeButton.setOnClickListener(v -> {
            db.itemDao().deleteItem(id);
            Toast.makeText(getContext(), "Item deleted", Toast.LENGTH_SHORT).show();
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainerView, new ViewItemsFragment())
                    .commit();
        });

        //Set the back button to pop the fragment
        Button backButton = view.findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> {
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainerView, new ViewItemsFragment())
                    .commit();
        });

        return view;
    }
}