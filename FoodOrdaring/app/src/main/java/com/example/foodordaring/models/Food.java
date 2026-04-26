package com.example.foodordaring.models;

public class Food {
    private int id;
    private String name;
    private String category;
    private double price;
    private int restaurantId;

    public Food(int id, String name, String category, double price, int restaurantId) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.restaurantId = restaurantId;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public int getRestaurantId() { return restaurantId; }
}
