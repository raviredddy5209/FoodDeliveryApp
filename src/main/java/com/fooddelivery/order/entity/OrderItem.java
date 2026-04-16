package com.fooddelivery.order.entity;

import com.fooddelivery.restaurant.entity.MenuItem;
import jakarta.persistence.*;

// Maps to 'order_items' table
// Each row = one item in an order
//
// Example Order #5:
//   Row 1: order_id=5, menu_item_id=3, quantity=2, price_at_order=280.0
//   Row 2: order_id=5, menu_item_id=7, quantity=1, price_at_order=45.0
//
// WHY price_at_order? Restaurant can change menu price later.
// We store the price at ORDER TIME so the bill stays correct.
@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ── RELATIONSHIP: Many OrderItems → One Order ─────────────────────
    // DB: order_items table has order_id (FK → orders.id)
    // This side OWNS the relationship (has the FK column)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    // ── RELATIONSHIP: Many OrderItems → One MenuItem ──────────────────
    // DB: order_items table has menu_item_id (FK → menu_items.id)
    // FetchType.EAGER — always load menu item with order item
    // We always need item name when showing order details
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "menu_item_id", nullable = false)
    private MenuItem menuItem;

    @Column(nullable = false)
    private Integer quantity;
    // How many of this item (e.g. 2x Butter Chicken)

    @Column(nullable = false)
    private Double priceAtOrder;
    // Price at time of order — NOT the current menu price
    // Ensures bill is accurate even if price changes later

    // ── Constructors ──────────────────────────────────────────────────
    public OrderItem() {}

    public OrderItem(Order order, MenuItem menuItem,
                     Integer quantity, Double priceAtOrder) {
        this.order = order;
        this.menuItem = menuItem;
        this.quantity = quantity;
        this.priceAtOrder = priceAtOrder;
    }

    // ── Getters and Setters ───────────────────────────────────────────
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }
    public MenuItem getMenuItem() { return menuItem; }
    public void setMenuItem(MenuItem menuItem) { this.menuItem = menuItem; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public Double getPriceAtOrder() { return priceAtOrder; }
    public void setPriceAtOrder(Double priceAtOrder) { this.priceAtOrder = priceAtOrder; }
}