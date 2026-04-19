package com.example.sedeco.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.sedeco.model.User;

/**
 * Data Access Object for User operations.
 */
@Dao
public interface UserDao {
    @Insert
    void insert(User user);

    @Query("SELECT * FROM users WHERE username = :username AND password = :password LIMIT 1")
    User login(String username, String password);

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    User getUserByUsername(String username);
}