package com.fooddelivery.order.dto;

import java.util.List;

//Frontend sends this when placing an order
//POST /api/customer/orders
//Body: {
//"restaurantId": 3,
//"deliveryAddress": "123 Main St",
//"notes": "No onions",
//"items": [
//  { "menuItemId": 5, "quantity": 2 },
//  { "menuItemId": 8, "quantity": 1 }
//]
//}
/*Use nested class when:
Child object belongs only to parent
Not reused anywhere else
Example:
Order → OrderItem
Request → inner payload */

public class OrderRequestDto {

	
	private Long restaurantId;
	private String deliveryAddress;
	private String notes;
	private List<OrderItemRequestDto> items;
	
	public OrderRequestDto() {
		// TODO Auto-generated constructor stub
	}
	//Nested DTO for each item
	public static class OrderItemRequestDto{
		
		
		private Long menuItemId;
		private Integer quantity;
		
		public OrderItemRequestDto() {
			// TODO Auto-generated constructor stub
		}

		public Long getMenuItemId() {
			return menuItemId;
		}

		public void setMenuItemId(Long menuItemId) {
			this.menuItemId = menuItemId;
		}

		public Integer getQuantity() {
			return quantity;
		}

		public void setQuantity(Integer quantity) {
			this.quantity = quantity;
		}
	}
	public Long getRestaurantId() {
		return restaurantId;
	}
	public void setRestaurantId(Long restaurantId) {
		this.restaurantId = restaurantId;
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
	public List<OrderItemRequestDto> getItems() {
		return items;
	}
	public void setItems(List<OrderItemRequestDto> items) {
		this.items = items;
	}
	
}
