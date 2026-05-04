package com.example.lostandfound;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.room.Room;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.List;



public class MapsFragment extends Fragment {
    private OnMapReadyCallback callback = new OnMapReadyCallback() {
        /**
         * Manipulates the map once available.
         * This callback is triggered when the map is ready to be used.
         * This is where we can add markers or lines, add listeners or move the camera.
         * In this case, we just add a marker near Sydney, Australia.
         * If Google Play services is not installed on the device, the user will be prompted to
         * install it inside the SupportMapFragment. This method will only be triggered once the
         * user has installed Google Play services and returned to the app.
         */
        @Override
        public void onMapReady(GoogleMap googleMap) {
            //LatLng sydney = new LatLng(-34, 151);
            //googleMap.addMarker(new MarkerOptions().position(sydney).title("Marker in Sydney"));

            //Get the search radius, default to 30
            SharedPreferences sharedPreferences = getContext().getSharedPreferences("session", Context.MODE_PRIVATE);
            int radius = sharedPreferences.getInt("Radius",30);

            //Get the user position
            LatLng userPosition = new LatLng(
                    sharedPreferences.getFloat("latitude", 0f),
                    sharedPreferences.getFloat("longitude", 0f)
            );
            //Google aready adds the current location so I really didnt need to do this
            //googleMap.addMarker(new MarkerOptions().position(userPosition).title("Current location").icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE)));

            //Get the database and all items
            AppDatabase db = Room.databaseBuilder(getContext(), AppDatabase.class, "item-database").allowMainThreadQueries().build();
            List<Item> items = db.itemDao().getAllItems();

            for (Item item : items) {
                //Check to see if all items are within the search radius using this fancy function for converting from 2 lat/lons to distance
                float distance = getDistanceFromLatLonInKm(item.latitude, item.longitude, (float) userPosition.latitude, (float) userPosition.longitude);
                if (distance < radius)
                {
                    float color = BitmapDescriptorFactory.HUE_YELLOW;

                    if (item.type.equals("Lost")) {
                        color = BitmapDescriptorFactory.HUE_RED;
                    } else if (item.type.equals("Found")) {
                        color = BitmapDescriptorFactory.HUE_GREEN;
                    }
                    //Add marker at the lat/long with colours for lost/found
                    googleMap.addMarker(new MarkerOptions().position(new LatLng(item.latitude, item.longitude)).title(item.name).icon(BitmapDescriptorFactory.defaultMarker(color)));
                }
            }
            //Set the camera to the users pos
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(userPosition,10));
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        //Bind the back button
        View view = inflater.inflate(R.layout.fragment_maps, container, false);
        Button backButton = view.findViewById(R.id.backButton);
        backButton.setOnClickListener(v ->
        {
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainerView, new HomeFragment())
                    .commit();
        });
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        SupportMapFragment mapFragment =
                (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(callback);
        }
    }

    //THIS IS THE FUNCTION I USED TO CONVERT LAT/LON TO DISTANCES, I GOT THIS FROM THIS STACK OVERFLOW POST
    //https://stackoverflow.com/questions/27928/calculate-distance-between-two-latitude-longitude-points-haversine-formula
    float getDistanceFromLatLonInKm(float lat1, float lon1, float lat2, float lon2) {
        var R = 6371; // Radius of the earth in km
        var dLat = deg2rad(lat2-lat1);  // deg2rad below
        var dLon = deg2rad(lon2-lon1);
        var a =
                Math.sin(dLat/2) * Math.sin(dLat/2) +
                        Math.cos(deg2rad(lat1)) * Math.cos(deg2rad(lat2)) *
                                Math.sin(dLon/2) * Math.sin(dLon/2)
                ;
        var c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
        var d = R * c; // Distance in km
        return (float) d;
    }
     float deg2rad(float deg) {
        return (float) (deg * (Math.PI/180));
    }
}