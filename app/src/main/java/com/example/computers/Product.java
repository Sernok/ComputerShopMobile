package com.example.computers;

public class Product {
    private String id;
    private String name;
    private String category;
    private double price;  // double для цены
    private int quantity;
    private String description;

    // Конструктор с double для цены
    public Product(String id, String name, String category, double price, int quantity, String description) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
        this.description = description;
    }

    // Геттеры
    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public String getDescription() { return description; }

    // Сеттеры
    public void setName(String name) { this.name = name; }
    public void setCategory(String category) { this.category = category; }
    public void setPrice(double price) { this.price = price; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setDescription(String description) { this.description = description; }

    // Для отображения в адаптере
    @Override
    public String toString() {
        return name + "\n" +
                category + " | " + String.format("%.0f", price) + "₽\n" +
                "В наличии: " + quantity;
    }
}