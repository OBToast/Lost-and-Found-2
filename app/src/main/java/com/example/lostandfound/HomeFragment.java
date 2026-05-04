package com.example.lostandfound;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;


public class HomeFragment extends Fragment {



    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        //Link the buttons to their fragments
        Button CreateAdvertButton = view.findViewById(R.id.CreateAdvertButton);
        CreateAdvertButton.setOnClickListener(v -> {
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainerView, new CreateAdvertFragment())
                    .commit();
        });

        Button DisplayItemsButton = view.findViewById(R.id.DisplayItemsButton);
        DisplayItemsButton.setOnClickListener(v -> {
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainerView, new ViewItemsFragment())
                    .commit();
        });

        //Save the radius and move to the maps fragment
        SharedPreferences sharedPreferences = getContext().getSharedPreferences("session", Context.MODE_PRIVATE);
        //sharedPreferences.getInt("Radius"
        EditText SearchRadiusEditText = view.findViewById(R.id.searchRadiusEditText);
        Button MapButton = view.findViewById(R.id.backButton);
        MapButton.setOnClickListener(v -> {
            sharedPreferences.edit().putInt("Radius", Integer.parseInt(SearchRadiusEditText.getText().toString())).apply();
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainerView, new MapsFragment())
                    .commit();
        });

        return view;
    }
}