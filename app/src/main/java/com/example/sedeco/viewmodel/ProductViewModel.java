package com.example.sedeco.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.sedeco.model.Order;
import com.example.sedeco.model.Product;
import com.example.sedeco.repository.AppRepository;

/**
 * ViewModel for a single product.
 */
public class ProductViewModel extends AndroidViewModel {

    private final AppRepository repository;

    public ProductViewModel(@NonNull Application application) {
        super(application);
        repository = new AppRepository(application);
    }

    public LiveData<Product> getProductById(int id) {
        return repository.getProductById(id);
    }

    public void insertProduct(Product product) {
        repository.insertProduct(product);
    }

    public void updateProduct(Product product) {
        repository.updateProduct(product);
    }

    public void deleteProduct(Product product) {
        repository.deleteProduct(product);
    }

    public void placeOrder(Order order) {
        repository.insertOrder(order);
    }
}