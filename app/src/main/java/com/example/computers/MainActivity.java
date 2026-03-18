package com.example.computers;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MainActivity extends AppCompatActivity {

    // UI элементы
    private GridView gvProducts;
    private EditText etSearch, etName, etCategory, etPrice, etQuantity, etDescription;
    private Button btnAdd, btnUpdate, btnDelete, btnClear, btnSearch;
    private Spinner spinnerCategory;

    // Данные
    private List<Product> productList;
    private ProductAdapter adapter;
    private Product selectedProduct = null;

    // Категории для фильтрации
    private String[] categories = {"Все", "Ноутбуки", "ПК", "Мониторы", "Комплектующие", "Периферия"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        initData();
        setupSpinners();
        setupListeners();
    }

    private void initViews() {
        gvProducts = findViewById(R.id.gvProducts);
        etSearch = findViewById(R.id.etSearch);
        etName = findViewById(R.id.etName);
        etCategory = findViewById(R.id.etCategory);
        etPrice = findViewById(R.id.etPrice);
        etQuantity = findViewById(R.id.etQuantity);
        etDescription = findViewById(R.id.etDescription);
        btnAdd = findViewById(R.id.btnAdd);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        btnClear = findViewById(R.id.btnClear);
        btnSearch = findViewById(R.id.btnSearch);
        spinnerCategory = findViewById(R.id.spinnerCategory);
    }

    private void initData() {
        productList = new ArrayList<>();

        // Добавляем тестовые данные
        productList.add(new Product(
                UUID.randomUUID().toString(),
                "MacBook Pro 16",
                "Ноутбуки",
                249990,
                3,
                "Apple M2 Pro, 16GB RAM, 512GB SSD"
        ));

        productList.add(new Product(
                UUID.randomUUID().toString(),
                "ASUS ROG Strix",
                "ПК",
                189990,
                1,
                "RTX 4080, Intel i9, 32GB RAM"
        ));

        productList.add(new Product(
                UUID.randomUUID().toString(),
                "Samsung Odyssey G9",
                "Мониторы",
                89990,
                0,
                "49'' QLED, 240Hz, 5K"
        ));

        productList.add(new Product(
                UUID.randomUUID().toString(),
                "Logitech MX Master 3",
                "Периферия",
                8990,
                15,
                "Беспроводная мышь"
        ));

        productList.add(new Product(
                UUID.randomUUID().toString(),
                "Intel Core i9-13900K",
                "Комплектующие",
                56990,
                7,
                "24 ядра, до 5.8GHz"
        ));

        adapter = new ProductAdapter(this, productList);
        gvProducts.setAdapter(adapter);
    }

    private void setupSpinners() {
        // Спиннер для категорий (фильтр)
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, categories);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);
    }

    private void setupListeners() {
        // Клик на товар для редактирования
        gvProducts.setOnItemClickListener((parent, view, position, id) -> {
            selectedProduct = productList.get(position);
            fillFieldsWithProduct(selectedProduct);
        });

        // Кнопка добавления
        btnAdd.setOnClickListener(v -> addProduct());

        // Кнопка обновления
        btnUpdate.setOnClickListener(v -> updateProduct());

        // Кнопка удаления
        btnDelete.setOnClickListener(v -> deleteProduct());

        // Кнопка очистки
        btnClear.setOnClickListener(v -> clearFields());

        // Кнопка поиска
        btnSearch.setOnClickListener(v -> searchProducts());

        // Фильтр по категории
        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filterByCategory(categories[position]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void addProduct() {
        if (!validateFields()) return;

        try {
            String name = etName.getText().toString().trim();
            String category = etCategory.getText().toString().trim();
            double price = Double.parseDouble(etPrice.getText().toString().trim());
            int quantity = Integer.parseInt(etQuantity.getText().toString().trim());
            String description = etDescription.getText().toString().trim();

            // Проверка уникальности имени товара
            if (isProductNameExists(name, null)) {
                showToast("Товар с таким названием уже существует");
                return;
            }

            Product product = new Product(
                    UUID.randomUUID().toString(),
                    name, category, price, quantity, description
            );

            productList.add(product);
            adapter.notifyDataSetChanged();
            clearFields();
            showToast("Товар добавлен");

        } catch (NumberFormatException e) {
            showToast("Ошибка в формате чисел");
        }
    }

    private void updateProduct() {
        if (selectedProduct == null) {
            showToast("Выберите товар для обновления");
            return;
        }

        if (!validateFields()) return;

        try {
            String name = etName.getText().toString().trim();
            String category = etCategory.getText().toString().trim();
            double price = Double.parseDouble(etPrice.getText().toString().trim());
            int quantity = Integer.parseInt(etQuantity.getText().toString().trim());
            String description = etDescription.getText().toString().trim();

            // Проверка уникальности имени (исключая текущий товар)
            if (isProductNameExists(name, selectedProduct.getId())) {
                showToast("Товар с таким названием уже существует");
                return;
            }

            selectedProduct.setName(name);
            selectedProduct.setCategory(category);
            selectedProduct.setPrice(price);
            selectedProduct.setQuantity(quantity);
            selectedProduct.setDescription(description);

            adapter.notifyDataSetChanged();
            clearFields();
            selectedProduct = null;
            showToast("Товар обновлен");

        } catch (NumberFormatException e) {
            showToast("Ошибка в формате чисел");
        }
    }

    private void deleteProduct() {
        if (selectedProduct == null) {
            showToast("Выберите товар для удаления");
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Подтверждение")
                .setMessage("Удалить товар \"" + selectedProduct.getName() + "\"?")
                .setPositiveButton("Да", (dialog, which) -> {
                    productList.remove(selectedProduct);
                    adapter.notifyDataSetChanged();
                    clearFields();
                    selectedProduct = null;
                    showToast("Товар удален");
                })
                .setNegativeButton("Нет", null)
                .show();
    }

    private void searchProducts() {
        String query = etSearch.getText().toString().trim().toLowerCase();

        if (query.isEmpty()) {
            // Показываем все товары
            adapter = new ProductAdapter(this, productList);
            gvProducts.setAdapter(adapter);
            return;
        }

        List<Product> searchResults = new ArrayList<>();
        for (Product product : productList) {
            if (product.getName().toLowerCase().contains(query) ||
                    product.getCategory().toLowerCase().contains(query) ||
                    product.getDescription().toLowerCase().contains(query)) {
                searchResults.add(product);
            }
        }

        if (searchResults.isEmpty()) {
            showToast("Ничего не найдено");
        }

        adapter = new ProductAdapter(this, searchResults);
        gvProducts.setAdapter(adapter);
    }

    private void filterByCategory(String category) {
        if (category.equals("Все")) {
            adapter = new ProductAdapter(this, productList);
        } else {
            List<Product> filtered = new ArrayList<>();
            for (Product product : productList) {
                if (product.getCategory().equals(category)) {
                    filtered.add(product);
                }
            }
            adapter = new ProductAdapter(this, filtered);
        }
        gvProducts.setAdapter(adapter);
    }

    private boolean validateFields() {
        if (TextUtils.isEmpty(etName.getText())) {
            showToast("Введите название товара");
            return false;
        }
        if (TextUtils.isEmpty(etCategory.getText())) {
            showToast("Введите категорию");
            return false;
        }
        if (TextUtils.isEmpty(etPrice.getText())) {
            showToast("Введите цену");
            return false;
        }
        if (TextUtils.isEmpty(etQuantity.getText())) {
            showToast("Введите количество");
            return false;
        }
        return true;
    }

    private boolean isProductNameExists(String name, String excludeId) {
        for (Product p : productList) {
            if (p.getName().equalsIgnoreCase(name) &&
                    (excludeId == null || !p.getId().equals(excludeId))) {
                return true;
            }
        }
        return false;
    }

    private void fillFieldsWithProduct(Product product) {
        etName.setText(product.getName());
        etCategory.setText(product.getCategory());
        etPrice.setText(String.valueOf(product.getPrice()));
        etQuantity.setText(String.valueOf(product.getQuantity()));
        etDescription.setText(product.getDescription());
    }

    private void clearFields() {
        etName.setText("");
        etCategory.setText("");
        etPrice.setText("");
        etQuantity.setText("");
        etDescription.setText("");
        selectedProduct = null;
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}