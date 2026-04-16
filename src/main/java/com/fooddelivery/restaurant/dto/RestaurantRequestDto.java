package com.fooddelivery.restaurant.dto;

// Frontend sends this when creating a restaurant
// POST /api/restaurant/create
// Body: { "name":"...", "address":"...", "city":"...", "cuisine":"..." }
public class RestaurantRequestDto {
    private String name;
    private String description;
    private String address;
    private String city;
    private String cuisine;
    private String imageUrl;

    public RestaurantRequestDto() {}

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getCuisine() { return cuisine; }
    public void setCuisine(String cuisine) { this.cuisine = cuisine; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}