 package com.fooddelivery.restaurant.dto;

// Frontend sends this when adding a menu item
// POST /api/restaurant/{id}/menu
public class MenuItemRequestDto {
    private String name;
    private String description;
    private Double price;
    private String category;
    private String imageUrl;

    public MenuItemRequestDto() {}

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
}