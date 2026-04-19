package com.example.sedeco.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.example.sedeco.model.Category;
import com.example.sedeco.model.Product;
import com.example.sedeco.repository.AppRepository;

import java.util.List;

/**
 * ViewModel for the Home screen.
 * Handles product listing, searching, filtering, and pending orders count.
 */
public class MainViewModel extends AndroidViewModel {

    private final AppRepository repository;
    private final LiveData<List<Product>> allProducts;
    private final LiveData<List<Category>> allCategories;
    private final LiveData<Integer> productCount;
    private final LiveData<Integer> pendingOrdersCount;
    
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    private final MutableLiveData<String> selectedCategory = new MutableLiveData<>("All");

    private final LiveData<List<Product>> filteredProducts;

    public MainViewModel(@NonNull Application application) {
        super(application);
        repository = new AppRepository(application);
        allProducts = repository.getAllProducts();
        allCategories = repository.getAllCategories();
        productCount = repository.getProductCount();
        pendingOrdersCount = repository.getPendingOrdersCount();

        filteredProducts = Transformations.switchMap(searchQuery, query -> {
            return Transformations.switchMap(selectedCategory, category -> {
                if (query != null && !query.isEmpty()) {
                    return repository.searchProducts(query);
                } else if (category.equals("All")) {
                    return allProducts;
                } else {
                    return repository.getProductsByCategory(category);
                }
            });
        });
    }

    public LiveData<List<Product>> getFilteredProducts() {
        return filteredProducts;
    }

    public LiveData<List<Category>> getAllCategories() {
        return allCategories;
    }

    public LiveData<Integer> getProductCount() {
        return productCount;
    }

    public LiveData<Integer> getPendingOrdersCount() {
        return pendingOrdersCount;
    }

    public void setSearchQuery(String query) {
        searchQuery.setValue(query);
    }

    public void setSelectedCategory(String category) {
        selectedCategory.setValue(category);
    }

    public void exportData() {
        List<Product> products = filteredProducts.getValue();
        if (products != null) {
            repository.exportToCSV(products);
        }
    }
}