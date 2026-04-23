package com.example.lostandfound;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;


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

        return view;
    }
}