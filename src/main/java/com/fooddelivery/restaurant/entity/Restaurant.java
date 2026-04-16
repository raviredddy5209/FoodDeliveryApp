package com.fooddelivery.restaurant.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fooddelivery.user.entity.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;

// Maps to 'restaurants' table
// Each restaurant belongs to one owner (User with ROLE_RESTAURANT_OWNER)
// One owner can have multiple restaurants → @ManyToOne from Restaurant to User
@Entity
@Table(name = "restaurants")
public class Restaurant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    // TEXT in MySQL for longer descriptions
    private String description;

    @Column(nullable = false)
    private String address;

    @Column(nullable = false)
    private String city;

    @Column
    private String cuisine;
    // e.g. "North Indian", "Chinese", "Pizza"

    @Column
    private String imageUrl;

    @Column(nullable = false)
    // Restaurant can toggle open/closed
    // Customers cannot order from closed restaurants
    private boolean isOpen = true;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // ── RELATIONSHIP: Many Restaurants → One Owner (User) ─────────────
    // Many restaurants can belong to one owner
    // DB: restaurants table has owner_id column (FK → users.id)
    // FetchType.LAZY = don't load User data unless explicitly accessed
    // Prevents extra DB query every time we load a restaurant
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    // @JoinColumn creates: ALTER TABLE restaurants ADD COLUMN owner_id BIGINT
    //                       ADD FOREIGN KEY (owner_id) REFERENCES users(id)
    private User owner;

    // ── Constructors ──────────────────────────────────────────────────
    public Restaurant() {}

    // ── Getters and Setters ───────────────────────────────────────────
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
    public boolean isOpen() { return isOpen; }
    public void setOpen(boolean open) { isOpen = open; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }
}