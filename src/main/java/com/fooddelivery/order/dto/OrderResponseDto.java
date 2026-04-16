package com.fooddelivery.order.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.fooddelivery.common.enums.OrderStatus;

// What we return to frontend about an order
 // Flattened — no nested entity objects that could cause lazy loading issues
public class OrderResponseDto {
	private Long orderId;
    private String customerName;
    private String customerEmail;
    private String restaurantName;
    private String deliveryAddress;
    private String notes;
    private OrderStatus status;
    private Double totalAmount;
    private LocalDateTime createdAt;
    private LocalDateTime deliveredAt;
    private List<OrderItemDto> items;
    
    // Nested DTO for items
    public static class OrderItemDto{
    	 private Long menuItemId;
         private String menuItemName;
         private Integer quantity;
         private Double priceAtOrder;
         private Double subtotal;
         
		public OrderItemDto(Long menuItemId, String menuItemName, Integer quantity, Double priceAtOrder) {
		 
			this.menuItemId = menuItemId;
			this.menuItemName = menuItemName;
			this.quantity = quantity;
			this.priceAtOrder = priceAtOrder;
			 
		}

		public Long getMenuItemId() {
			return menuItemId;
		}

		public void setMenuItemId(Long menuItemId) {
			this.menuItemId = menuItemId;
		}

		public String getMenuItemName() {
			return menuItemName;
		}

		public void setMenuItemName(String menuItemName) {
			this.menuItemName = menuItemName;
		}

		public Integer getQuantity() {
			return quantity;
		}

		public void setQuantity(Integer quantity) {
			this.quantity = quantity;
		}

		public Double getPriceAtOrder() {
			return priceAtOrder;
		}

		public void setPriceAtOrder(Double priceAtOrder) {
			this.priceAtOrder = priceAtOrder;
		}

		public Double getSubtotal() {
			return subtotal;
		}

		public void setSubtotal(Double subtotal) {
			this.subtotal = subtotal;
		}
         
    }

	public OrderResponseDto() {
		 
	}

	public OrderResponseDto(Long orderId, String customerName, String customerEmail, String restaurantName,
			String deliveryAddress, String notes, OrderStatus status, Double totalAmount, LocalDateTime createdAt,
			LocalDateTime deliveredAt) {
		 
		this.orderId = orderId;
		this.customerName = customerName;
		this.customerEmail = customerEmail;
		this.restaurantName = restaurantName;
		this.deliveryAddress = deliveryAddress;
		this.notes = notes;
		this.status = status;
		this.totalAmount = totalAmount;
		this.createdAt = createdAt;
		this.deliveredAt = deliveredAt;
		
	}

	public Long getOrderId() {
		return orderId;
	}

	public void setOrderId(Long orderId) {
		this.orderId = orderId;
	}

	public String getCustomerName() {
		return customerName;
	}

	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}

	public String getCustomerEmail() {
		return customerEmail;
	}

	public void setCustomerEmail(String customerEmail) {
		this.customerEmail = customerEmail;
	}

	public String getRestaurantName() {
		return restaurantName;
	}

	public void setRestaurantName(String restaurantName) {
		this.restaurantName = restaurantName;
	}

	public String getDeliveryAddress() {
		return deliveryAddress;
	}

	public void setDeliveryAddress(String deliveryAddress) {
		this.deliveryAddress = deliveryAddress;
	}

	public String getNotes() {
		return notes;
	}

	public void setNotes(String notes) {
		this.notes = notes;
	}

	public OrderStatus getStatus() {
		return status;
	}

	public void setStatus(OrderStatus status) {
		this.status = status;
	}

	public Double getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(Double totalAmount) {
		this.totalAmount = totalAmount;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public LocalDateTime getDeliveredAt() {
		return deliveredAt;
	}

	public void setDeliveredAt(LocalDateTime deliveredAt) {
		this.deliveredAt = deliveredAt;
	}

	public List<OrderItemDto> getItems() {
		return items;
	}

	public void setItems(List<OrderItemDto> items) {
		this.items = items;
	}
    
}
