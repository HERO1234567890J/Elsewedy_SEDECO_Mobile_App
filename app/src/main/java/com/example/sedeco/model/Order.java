package com.example.sedeco.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "orders")
public class Order {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private int productId;
    private String status; // "Pending"
    private long timestamp;

    public Order(int productId, String status, long timestamp) {
        this.productId = productId;
        this.status = status;
        this.timestamp = timestamp;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getProductId() { return productId; }
    public String getStatus() { return status; }
    public long getTimestamp() { return timestamp; }
}