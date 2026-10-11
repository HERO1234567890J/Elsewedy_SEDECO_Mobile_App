package com.example.sedeco;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sedeco.adapter.ProductAdapter;
import com.example.sedeco.model.Category;
import com.example.sedeco.viewmodel.MainViewModel;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

/**
 * Main Home screen displaying products with search and filter functionality.
 * UI is adjusted based on the logged-in user's role from SessionManager.
 */
public class HomeActivity extends AppCompatActivity {

    private MainViewModel viewModel;
    private ProductAdapter adapter;
    private SessionManager sessionManager;

    private TextView tvTotalProducts, tvPendingOrders;
    private EditText etSearch;
    private ChipGroup chipGroupCategories;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        sessionManager = SessionManager.getInstance(this);

        initViews();
        setupRecyclerView();
        setupViewModel();
        setupListeners();
    }

    private void initViews() {
        tvTotalProducts = findViewById(R.id.tv_total_products_count);
        tvPendingOrders = findViewById(R.id.tv_pending_orders_count);
        etSearch = findViewById(R.id.et_search);
        chipGroupCategories = findViewById(R.id.chip_group_categories);
        FloatingActionButton fabAdd = findViewById(R.id.fab_add_product);

        // Logout button
        android.widget.ImageButton btnLogout = findViewById(R.id.btn_logout);
        btnLogout.setOnClickListener(v -> {
            sessionManager.logout();
            Intent loginIntent = new Intent(HomeActivity.this, LoginActivity.class);
            loginIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(loginIntent);
            finish();
        });

        // Show/Hide FAB based on user role from SessionManager
        fabAdd.setVisibility(sessionManager.isAdmin() ? View.VISIBLE : View.GONE);
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, AddEditProductActivity.class);
            startActivity(intent);
        });
    }

    private void setupRecyclerView() {
        RecyclerView recyclerView = findViewById(R.id.rv_products);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true); // Optimization for scrolling

        adapter = new ProductAdapter(product -> {
            Intent intent;
            if (sessionManager.isAdmin()) {
                intent = new Intent(HomeActivity.this, AddEditProductActivity.class);
            } else {
                intent = new Intent(HomeActivity.this, ProductDetailsActivity.class);
            }
            intent.putExtra("PRODUCT_ID", product.getId());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        // Observe product list changes
        viewModel.getFilteredProducts().observe(this, products -> {
            if (products != null) {
                adapter.submitList(products);
            }
        });

        // Observe total product count
        viewModel.getProductCount().observe(this, count -> tvTotalProducts.setText(String.valueOf(count != null ? count : 0)));

        // Observe dynamic pending orders count from DB
        viewModel.getPendingOrdersCount().observe(this, count -> {
            tvPendingOrders.setText(String.valueOf(count != null ? count : 0));
        });

        // Observe categories to build filter chips
        viewModel.getAllCategories().observe(this, categories -> {
            if (categories != null) {
                updateCategoryChips(categories);
            }
        });
    }

    private void updateCategoryChips(List<Category> categories) {
        int childCount = chipGroupCategories.getChildCount();
        if (childCount > 1) {
            chipGroupCategories.removeViews(1, childCount - 1);
        }

        for (Category category : categories) {
            Chip chip = new Chip(this);
            chip.setText(category.getName());
            chip.setCheckable(true);
            chip.setClickable(true);
            chip.setTag(category.getName());
            chipGroupCategories.addView(chip);
        }
    }

    private void setupListeners() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setSearchQuery(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        chipGroupCategories.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                viewModel.setSelectedCategory("All");
            } else {
                Chip chip = findViewById(checkedIds.get(0));
                if (chip != null) {
                    if (chip.getId() == R.id.chip_all) {
                        viewModel.setSelectedCategory("All");
                    } else {
                        viewModel.setSelectedCategory(chip.getText().toString());
                    }
                }
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.home_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_export) {
            viewModel.exportData();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}