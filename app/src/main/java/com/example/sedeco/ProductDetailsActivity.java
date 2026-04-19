package com.example.sedeco;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.sedeco.model.Order;
import com.example.sedeco.model.Product;
import com.example.sedeco.viewmodel.ProductViewModel;

import java.util.Locale;

/**
 * Activity for displaying product details to a worker.
 * Allows adjusting order quantity and placing an order with validation.
 */
public class ProductDetailsActivity extends AppCompatActivity {

    private TextView tvName, tvCategory, tvStock, tvPrice, tvUnit, tvOrderQty, tvOrderCalc, tvTotalOrderPrice;
    private ImageButton btnMinus, btnPlus;
    private Button btnPlaceOrder;

    private ProductViewModel viewModel;
    private int productId;
    private Product currentProduct;
    private int orderQuantity = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_details);

        productId = getIntent().getIntExtra("PRODUCT_ID", -1);

        initViews();
        setupViewModel();
        setupListeners();
    }

    private void initViews() {
        tvName = findViewById(R.id.tv_detail_name);
        tvCategory = findViewById(R.id.tv_detail_category);
        tvStock = findViewById(R.id.tv_detail_stock);
        tvPrice = findViewById(R.id.tv_detail_price);
        tvUnit = findViewById(R.id.tv_detail_unit);
        tvOrderQty = findViewById(R.id.tv_order_quantity);
        tvOrderCalc = findViewById(R.id.tv_order_calc);
        tvTotalOrderPrice = findViewById(R.id.tv_total_order_price);
        btnMinus = findViewById(R.id.btn_order_minus);
        btnPlus = findViewById(R.id.btn_order_plus);
        btnPlaceOrder = findViewById(R.id.btn_place_order);

        findViewById(R.id.toolbar).setOnClickListener(v -> finish());
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(ProductViewModel.class);
        viewModel.getProductById(productId).observe(this, product -> {
            if (product != null) {
                currentProduct = product;
                displayProductDetails();
            }
        });
    }

    private void displayProductDetails() {
        tvName.setText(currentProduct.getName());
        tvCategory.setText(currentProduct.getCategory());
        tvStock.setText(String.valueOf(currentProduct.getQuantity()));
        tvPrice.setText(String.format(Locale.getDefault(), "EGP %.0f", currentProduct.getPrice()));
        tvUnit.setText(currentProduct.getUnitType());
        updateOrderUI();
    }

    private void setupListeners() {
        btnPlus.setOnClickListener(v -> {
            if (currentProduct != null && orderQuantity < currentProduct.getQuantity()) {
                orderQuantity++;
                updateOrderUI();
            } else {
                Toast.makeText(this, "Cannot exceed available stock", Toast.LENGTH_SHORT).show();
            }
        });

        btnMinus.setOnClickListener(v -> {
            if (orderQuantity > 0) {
                orderQuantity--;
                updateOrderUI();
            } else {
                // Rule 4: Quantity cannot go below 0
                Toast.makeText(this, "Quantity cannot be less than 0", Toast.LENGTH_SHORT).show();
            }
        });

        btnPlaceOrder.setOnClickListener(v -> {
            if (currentProduct != null) {
                if (orderQuantity <= 0) {
                    Toast.makeText(this, "Please select at least 1 item", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                // 1. Create Order entry
                Order newOrder = new Order(currentProduct.getId(), "Pending", System.currentTimeMillis());
                viewModel.placeOrder(newOrder);

                // 2. Update Product stock
                int newStock = currentProduct.getQuantity() - orderQuantity;
                currentProduct.setQuantity(newStock);
                viewModel.updateProduct(currentProduct);

                playSuccessSound();
                Toast.makeText(this, "Order placed successfully!", Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }

    private void updateOrderUI() {
        if (currentProduct == null) return;
        
        tvOrderQty.setText(String.format(Locale.getDefault(), "%d %s", orderQuantity, currentProduct.getUnitType()));
        tvOrderCalc.setText(String.format(Locale.getDefault(), "%d × EGP %.0f", orderQuantity, currentProduct.getPrice()));
        double total = orderQuantity * currentProduct.getPrice();
        tvTotalOrderPrice.setText(String.format(Locale.getDefault(), "EGP %,.0f", total));
    }

    private void playSuccessSound() {
        MediaPlayer mp = MediaPlayer.create(this, R.raw.notification_sound);
        if (mp != null) {
            mp.setOnCompletionListener(MediaPlayer::release);
            mp.start();
        }
    }
}