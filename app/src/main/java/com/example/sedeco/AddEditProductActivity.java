package com.example.sedeco;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.sedeco.model.Category;
import com.example.sedeco.model.Product;
import com.example.sedeco.viewmodel.ProductViewModel;
import com.example.sedeco.viewmodel.MainViewModel;

import java.util.ArrayList;
import java.util.List;

/**
 * Activity for adding/editing products with strict validation and feedback.
 */
public class AddEditProductActivity extends AppCompatActivity {

    private EditText etName, etQuantity, etPrice;
    private Spinner spinnerCategory;
    private TextView tvToolbarTitle, tvStatusTag;
    private Button btnSave, btnDelete;
    private ImageButton btnDecrease, btnIncrease;

    private ProductViewModel productViewModel;
    private MainViewModel mainViewModel;
    private int productId = -1;
    private Product currentProduct;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_product);

        productId = getIntent().getIntExtra("PRODUCT_ID", -1);

        initViews();
        setupViewModels();
        setupListeners();

        if (productId != -1) {
            loadProductData();
        }
    }

    private void initViews() {
        etName = findViewById(R.id.et_product_name);
        etQuantity = findViewById(R.id.et_quantity);
        etPrice = findViewById(R.id.et_price);
        spinnerCategory = findViewById(R.id.spinner_category);
        tvToolbarTitle = findViewById(R.id.tv_toolbar_title);
        tvStatusTag = findViewById(R.id.tv_status_tag);
        btnSave = findViewById(R.id.btn_save_product);
        btnDelete = findViewById(R.id.btn_delete_product);
        btnDecrease = findViewById(R.id.btn_decrease_qty);
        btnIncrease = findViewById(R.id.btn_increase_qty);

        findViewById(R.id.toolbar).setOnClickListener(v -> finish());
    }

    private void setupViewModels() {
        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);
        mainViewModel = new ViewModelProvider(this).get(MainViewModel.class);

        mainViewModel.getAllCategories().observe(this, categories -> {
            if (categories != null) {
                List<String> categoryNames = new ArrayList<>();
                for (Category c : categories) {
                    categoryNames.add(c.getName());
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                        android.R.layout.simple_spinner_item, categoryNames);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerCategory.setAdapter(adapter);

                if (currentProduct != null) {
                    int pos = adapter.getPosition(currentProduct.getCategory());
                    spinnerCategory.setSelection(pos);
                }
            }
        });
    }

    private void loadProductData() {
        tvToolbarTitle.setText(R.string.edit_product);
        tvStatusTag.setText(R.string.editing_label);
        btnSave.setText(R.string.update_product);
        btnDelete.setVisibility(View.VISIBLE);

        productViewModel.getProductById(productId).observe(this, product -> {
            if (product != null) {
                currentProduct = product;
                etName.setText(product.getName());
                etQuantity.setText(String.valueOf(product.getQuantity()));
                etPrice.setText(String.valueOf(product.getPrice()));
            }
        });
    }

    private void setupListeners() {
        btnIncrease.setOnClickListener(v -> {
            int qty = getQuantity();
            etQuantity.setText(String.valueOf(qty + 1));
            etQuantity.setError(null);
        });

        btnDecrease.setOnClickListener(v -> {
            int qty = getQuantity();
            if (qty > 0) {
                etQuantity.setText(String.valueOf(qty - 1));
                etQuantity.setError(null);
            } else {
                Toast.makeText(this, "Quantity cannot be less than 0", Toast.LENGTH_SHORT).show();
            }
        });

        btnSave.setOnClickListener(v -> validateAndSave());

        btnDelete.setOnClickListener(v -> {
            if (currentProduct != null) {
                productViewModel.deleteProduct(currentProduct);
                Toast.makeText(this, "Product deleted", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private int getQuantity() {
        try {
            return Integer.parseInt(etQuantity.getText().toString());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void validateAndSave() {
        String name = etName.getText().toString().trim();
        String qtyStr = etQuantity.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        boolean isValid = true;

        // Name Validation: min 3 chars, text only
        if (name.isEmpty()) {
            etName.setError("Product name cannot be empty");
            isValid = false;
        } else if (name.length() < 3) {
            etName.setError("Minimum 3 characters required");
            isValid = false;
        } else if (!name.matches("[a-zA-Z\\s]+")) {
            etName.setError("Text only (no numbers)");
            isValid = false;
        }

        // Quantity Validation: numbers only, >= 0
        int quantity = -1;
        if (qtyStr.isEmpty()) {
            etQuantity.setError("Quantity cannot be empty");
            isValid = false;
        } else {
            try {
                quantity = Integer.parseInt(qtyStr);
                if (quantity < 0) {
                    etQuantity.setError("Quantity must be ≥ 0");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                etQuantity.setError("Numbers only");
                isValid = false;
            }
        }

        // Price Validation: numbers only, > 0
        double price = -1;
        if (priceStr.isEmpty()) {
            etPrice.setError("Price cannot be empty");
            isValid = false;
        } else {
            try {
                price = Double.parseDouble(priceStr);
                if (price <= 0) {
                    etPrice.setError("Price must be > 0");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                etPrice.setError("Numbers only");
                isValid = false;
            }
        }

        if (!isValid) return;

        String category = spinnerCategory.getSelectedItem() != null ? 
                          spinnerCategory.getSelectedItem().toString() : "Uncategorized";

        if (productId == -1) {
            Product newProduct = new Product(name, category, quantity, price, "pcs");
            productViewModel.insertProduct(newProduct);
            playSuccessSound();
            Toast.makeText(this, "Product added", Toast.LENGTH_SHORT).show();
        } else {
            currentProduct.setName(name);
            currentProduct.setCategory(category);
            currentProduct.setQuantity(quantity);
            currentProduct.setPrice(price);
            productViewModel.updateProduct(currentProduct);
            playSuccessSound();
            Toast.makeText(this, "Product updated", Toast.LENGTH_SHORT).show();
        }
        finish();
    }

    private void playSuccessSound() {
        MediaPlayer mp = MediaPlayer.create(this, R.raw.notification_sound);
        if (mp != null) {
            mp.setOnCompletionListener(MediaPlayer::release);
            mp.start();
        }
    }
}