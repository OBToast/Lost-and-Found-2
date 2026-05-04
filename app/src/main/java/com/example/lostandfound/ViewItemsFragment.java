package com.example.lostandfound;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.SearchView;

import java.util.ArrayList;
import java.util.List;

public class ViewItemsFragment extends Fragment {

    List<Item> items;
    ItemAdapter adapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        //Get the view
        View view = inflater.inflate(R.layout.fragment_view_items, container, false);

        //Get the items from the database
        AppDatabase db = Room.databaseBuilder(getContext(), AppDatabase.class, "item-database").allowMainThreadQueries().build();
        items = db.itemDao().getAllItems();

        //Get the shared preferences
        SharedPreferences sharedPreferences = requireContext().getSharedPreferences("session", Context.MODE_PRIVATE);

        //Bind the back button to pop fragment
        Button backButton = view.findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> {
                    getParentFragmentManager()
                            .beginTransaction()
                            .replace(R.id.fragmentContainerView, new HomeFragment())
                            .commit();
                }
        );

        //Get the recycler view, set its layout manager and make its adapter
        RecyclerView recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ItemAdapter(items, item -> {
            //Put the item's ID in shared preferences when clicked
            sharedPreferences.edit().putInt("item", item.id).apply();

            //Transition to the item detail fragment
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainerView, new ItemDetailFragment())
                    .addToBackStack(null)
                    .commit();
        });
        recyclerView.setAdapter(adapter);

        //Get the search view and set its query listener
        SearchView searchView = view.findViewById(R.id.searchView);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {

            //Run query every text change
            @Override
            public boolean onQueryTextChange(String newText) {
                filter(newText);
                return true;
            }

            //Run query when submitted
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }
        });
        return view;
    }

    //Filter function for matching the items to the text
    private void filter(String text) {
        //Create a new list to store successfully filtered items
        List<Item> filteredList = new ArrayList<>();

        //Check each item in items to see if the text is in their name, description, location, or lost/found
        //UPDATE can no longer search by location, because nobody is going to be able to search by exact lat/long and they can just use the map instead
        for (Item item : items) {
            if (item.GetName().toLowerCase().contains(text.toLowerCase())
                    || item.GetLostOrFound().toLowerCase().contains(text.toLowerCase())
                    || item.description.toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(item);
            }
        }
        //Update the adapter with new info
        adapter.updateList(filteredList);
    }
}