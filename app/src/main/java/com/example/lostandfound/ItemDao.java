package com.example.lostandfound;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ItemDao {

    @Insert
    void insertItem(Item item);

    @Query("SELECT * FROM Item ORDER BY id DESC")
    List<Item> getAllItems();

    @Query("SELECT * FROM Item WHERE id = :id")
    Item getItemById(int id);

    @Query("DELETE FROM Item WHERE id = :id")
    void deleteItem(int id);
}