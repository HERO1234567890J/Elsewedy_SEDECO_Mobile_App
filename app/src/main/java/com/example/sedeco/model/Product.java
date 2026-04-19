package com.example.sedeco.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Entity class representing an inventory product.
 */
@Entity(tableName = "products")
public class Product {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String name;
    private String category;
    private int quantity;
    private double price;
    private String unitType; // e.g., "pcs", "meters"

    public Product(String name, String category, int quantity, double price, String unitType) {
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.price = price;
        this.unitType = unitType;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public String getUnitType() { return unitType; }
    public void setUnitType(String unitType) { this.unitType = unitType; }
}