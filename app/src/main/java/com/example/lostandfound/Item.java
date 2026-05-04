package com.example.lostandfound;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
//Create a class for items, with a type (lost or found), name, phone, desc, date, location and image Uri
@Entity
public class Item {
    @PrimaryKey(autoGenerate = true)
    public int id;
    String type;
    String name;
    String phone;
    String description;
    String date;
    //String location;
    Float latitude;
    Float longitude;
    String imageUri;
    public Item(String type, String name, String phone,
                String description, String date, Float latitude, Float longitude, String imageUri) {
        this.type = type;
        this.name = name;
        this.phone = phone;
        this.description = description;
        this.date = date;
        //this.location = location;
        this.latitude = latitude;
        this.longitude = longitude;
        this.imageUri = imageUri;
    }
    public String GetName()
    {
        return name;
    }
    public String GetLostOrFound()
    {
        return type;
    }
}