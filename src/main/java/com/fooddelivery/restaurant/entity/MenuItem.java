package com.fooddelivery.restaurant.entity;

import jakarta.persistence.*;

// Maps to 'menu_items' table
// Each menu item belongs to ONE restaurant
// One restaurant has MANY menu items → @ManyToOne from MenuItem to Restaurant
@Entity
@Table(name = "menu_items")
public class MenuItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;
    // e.g. "Butter Chicken"

    @Column
    private String description;
    // e.g. "Rich creamy tomato gravy with tender chicken pieces"

    @Column(nullable = false)
    private Double price;
    // e.g. 280.0

    @Column
    private String category;
    // e.g. "Main Course", "Starter", "Dessert", "Beverage"

    @Column
    private String imageUrl;

    @Column(nullable = false)
    // Restaurant can mark item unavailable without deleting
    // e.g. ingredient out of stock
    private boolean isAvailable = true;

    // ── RELATIONSHIP: Many MenuItems → One Restaurant ─────────────────
    // DB: menu_items table has restaurant_id column (FK → restaurants.id)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    // ── Constructors ──────────────────────────────────────────────────
    public MenuItem() {}

    // ── Getters and Setters ───────────────────────────────────────────
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }
    public Restaurant getRestaurant() { return restaurant; }
    public void setRestaurant(Restaurant restaurant) { this.restaurant = restaurant; }
}