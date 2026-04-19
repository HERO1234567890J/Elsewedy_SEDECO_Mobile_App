package com.example.sedeco.repository;

import android.app.Application;
import android.os.Environment;
import android.widget.Toast;

import androidx.lifecycle.LiveData;

import com.example.sedeco.db.AppDatabase;
import com.example.sedeco.db.CategoryDao;
import com.example.sedeco.db.OrderDao;
import com.example.sedeco.db.ProductDao;
import com.example.sedeco.model.Category;
import com.example.sedeco.model.Order;
import com.example.sedeco.model.Product;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

/**
 * Repository class that abstracts access to multiple data sources.
 */
public class AppRepository {

    private final ProductDao productDao;
    private final CategoryDao categoryDao;
    private final OrderDao orderDao;
    private final LiveData<List<Product>> allProducts;
    private final LiveData<List<Category>> allCategories;
    private final Application application;

    public AppRepository(Application application) {
        this.application = application;
        AppDatabase db = AppDatabase.getDatabase(application);
        productDao = db.productDao();
        categoryDao = db.categoryDao();
        orderDao = db.orderDao();
        allProducts = productDao.getAllProducts();
        allCategories = categoryDao.getAllCategories();
    }

    // Product methods
    public LiveData<List<Product>> getAllProducts() { return allProducts; }
    public LiveData<List<Product>> getProductsByCategory(String category) { return productDao.getProductsByCategory(category); }
    public LiveData<List<Product>> searchProducts(String query) { return productDao.searchProducts("%" + query + "%"); }
    public LiveData<Integer> getProductCount() { return productDao.getProductCount(); }
    public LiveData<Product> getProductById(int id) { return productDao.getProductById(id); }
    public void insertProduct(Product product) { AppDatabase.databaseWriteExecutor.execute(() -> productDao.insert(product)); }
    public void updateProduct(Product product) { AppDatabase.databaseWriteExecutor.execute(() -> productDao.update(product)); }
    public void deleteProduct(Product product) { AppDatabase.databaseWriteExecutor.execute(() -> productDao.delete(product)); }

    // Category methods
    public LiveData<List<Category>> getAllCategories() { return allCategories; }
    public void insertCategory(Category category) { AppDatabase.databaseWriteExecutor.execute(() -> categoryDao.insert(category)); }

    // Order methods
    public LiveData<Integer> getPendingOrdersCount() {
        return orderDao.getPendingOrdersCount();
    }

    public void insertOrder(Order order) {
        AppDatabase.databaseWriteExecutor.execute(() -> orderDao.insert(order));
    }

    /**
     * Exports product data to a CSV file in local storage.
     */
    public void exportToCSV(List<Product> products) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            File folder = application.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
            File file = new File(folder, "inventory_export.csv");

            try (FileWriter writer = new FileWriter(file)) {
                writer.append("ID,Name,Category,Quantity,Price,Unit\n");
                for (Product p : products) {
                    writer.append(String.valueOf(p.getId())).append(",")
                            .append(p.getName()).append(",")
                            .append(p.getCategory()).append(",")
                            .append(String.valueOf(p.getQuantity())).append(",")
                            .append(String.valueOf(p.getPrice())).append(",")
                            .append(p.getUnitType()).append("\n");
                }
                writer.flush();
                new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> 
                    Toast.makeText(application, "Exported to: " + file.getAbsolutePath(), Toast.LENGTH_LONG).show());
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }
}