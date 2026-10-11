package com.example.sedeco.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.sedeco.model.Product;

import java.util.List;

/**
 * Data Access Object for Product operations.
 */
@Dao
public interface ProductDao {
    @Insert
    void insert(Product product);

    @Update
    void update(Product product);

    @Delete
    void delete(Product product);

    @Query("SELECT * FROM products ORDER BY name ASC")
    LiveData<List<Product>> getAllProducts();

    @Query("SELECT * FROM products WHERE category = :category ORDER BY name ASC")
    LiveData<List<Product>> getProductsByCategory(String category);

    @Query("SELECT * FROM products WHERE name LIKE :searchQuery OR category LIKE :searchQuery")
    LiveData<List<Product>> searchProducts(String searchQuery);

    @Query("SELECT COUNT(*) FROM products")
    LiveData<Integer> getProductCount();

    @Query("SELECT * FROM products WHERE id = :id")
    LiveData<Product> getProductById(int id);

    /** Atomically decreases stock only if enough is available. Returns rows updated (0 = not enough stock). */
    @Query("UPDATE products SET quantity = quantity - :qty WHERE id = :id AND quantity >= :qty")
    int decreaseStockIfAvailable(int id, int qty);
}