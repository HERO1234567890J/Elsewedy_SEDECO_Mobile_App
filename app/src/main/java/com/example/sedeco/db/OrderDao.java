package com.example.sedeco.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.sedeco.model.Order;

import java.util.List;

@Dao
public interface OrderDao {
    @Insert
    void insert(Order order);

    @Query("SELECT COUNT(*) FROM orders WHERE status = 'Pending'")
    LiveData<Integer> getPendingOrdersCount();
}