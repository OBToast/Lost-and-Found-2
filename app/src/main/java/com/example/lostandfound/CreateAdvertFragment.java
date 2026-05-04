package com.example.lostandfound;

import android.content.Context;
import android.content.SharedPreferences;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.fragment.app.Fragment;
import androidx.room.Room;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
//import com.bumptech.glide.Glide;

public class CreateAdvertFragment extends Fragment {

    String imagePath = "";
    Uri selectedImageUri = null;
    ImageView imagePreview;
    ActivityResultLauncher<String> imagePickerLauncher = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
        if (uri != null) {
            selectedImageUri = uri;
            imagePath = uri.toString();
            imagePreview.setVisibility(android.view.View.VISIBLE);
            imagePreview.setImageURI(uri);
            //Glide.with(this).load(uri).centerCrop().into(imagePreview);
        }
    });

    float latitude = 0f;
    float longitude = 0f;


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        SharedPreferences sharedPreferences = requireContext().getSharedPreferences("session", Context.MODE_PRIVATE);

        //Inflate the view
        View view = inflater.inflate(R.layout.fragment_create_advert, container, false);

        //Get the database
        AppDatabase db = Room.databaseBuilder(getContext(), AppDatabase.class, "item-database").allowMainThreadQueries().build();

        //Get the image preview reference
        imagePreview = view.findViewById(R.id.imagePreview);

        //set up the image picker button
        Button imagePickerButton = view.findViewById(R.id.imagePickerButton);
        imagePickerButton.setOnClickListener(v -> imagePickerLauncher.launch("image/*"));

        //Set the back button
        Button backButton = view.findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> {
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainerView, new HomeFragment())
                    .commit();
        });

        //Get the fields for all of the data we need
        EditText nameEditText = view.findViewById(R.id.nameEditText);
        EditText phoneEditText = view.findViewById(R.id.phoneEditText);
        EditText descriptionEditText = view.findViewById(R.id.descriptionEditText);
        TextView locationEditText = view.findViewById(R.id.locationEditText);
        RadioButton lostButton = view.findViewById(R.id.lostButton);
        RadioButton foundButton = view.findViewById(R.id.foundButton);
        TextView dateText = view.findViewById(R.id.dateEditText);
        Button locationButton = view.findViewById(R.id.locationButton);

        //location button stuff
        locationButton.setOnClickListener(v -> {
            latitude = sharedPreferences.getFloat("latitude", 0f);
            longitude = sharedPreferences.getFloat("longitude", 0f);
            locationEditText.setText(String.valueOf(latitude) + ", " + String.valueOf(longitude));
        });

        //Set the date to now with this format
        dateText.setText(new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date()));

        //Set the save button function
        Button saveButton = view.findViewById(R.id.saveButton);
        saveButton.setOnClickListener(v -> {
            //Extract the data
            String name = nameEditText.getText().toString();
            String phone = phoneEditText.getText().toString();
            String description = descriptionEditText.getText().toString();
            String date = dateText.getText().toString();
            //String location = locationEditText.getText().toString();

            //Check validation
            if (!lostButton.isChecked() && !foundButton.isChecked())
            {
                Toast.makeText(getContext(), "Please select lost or found", Toast.LENGTH_SHORT).show();
                return;
            }
            if (selectedImageUri == null) {
                Toast.makeText(getContext(), "Please upload an image", Toast.LENGTH_SHORT).show();
                return;
            }
            if (name.length() < 3) {
                Toast.makeText(getContext(), "Name too short", Toast.LENGTH_SHORT).show();
                return;
            }
            if (phone.length() < 8) {
                Toast.makeText(getContext(), "Please enter a valid phone number", Toast.LENGTH_SHORT).show();
                return;
            }
            if (date.isEmpty()) {
                Toast.makeText(getContext(), "Please enter a valid date", Toast.LENGTH_SHORT).show();
                return;
            }
            if (latitude == 0f || longitude == 0f) {
                Toast.makeText(getContext(), "Please enter a valid location", Toast.LENGTH_SHORT).show();
                return;
            }
            //Set the item type whether its lost or found, found is default
            String type = "Found";
            if (lostButton.isChecked())
                type = "Lost";
            //I decided to make descriptions optional, some people might not know anything about an item
            //Insert the new item into the db
            db.itemDao().insertItem(new Item(type, name, phone, description, date, latitude, longitude, imagePath));
            Toast.makeText(getContext(), "Post saved", Toast.LENGTH_SHORT).show();

            //Transitiion to the view items fragment
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainerView, new ViewItemsFragment())
                    .commit();
        });

        return view;

    }
}