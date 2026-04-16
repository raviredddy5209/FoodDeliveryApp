package com.fooddelivery.restaurant.dto;

public class RestaurantResponseDto {
	 private Long id;
	    private String name;
	    private String description;
	    private String address;
	    private String city;
	    private String cuisine;
	    private String imageUrl;
	    private String ownerEmail;
	    private boolean open;
		public RestaurantResponseDto() {
		 
		}
		public RestaurantResponseDto(Long id, String name, String description, String address, String city,
				String cuisine, String imageUrl, String ownerEmail,boolean open) {
			super();
			this.id = id;
			this.name = name;
			this.description = description;
			this.address = address;
			this.city = city;
			this.cuisine = cuisine;
			this.imageUrl = imageUrl;
			this.ownerEmail = ownerEmail;
			this.open=open;
		}
		public boolean isOpen() {
			return open;
		}
		public void setOpen(boolean open) {
			this.open = open;
		}
		public Long getId() {
			return id;
		}
		public void setId(Long id) {
			this.id = id;
		}
		public String getName() {
			return name;
		}
		public void setName(String name) {
			this.name = name;
		}
		public String getDescription() {
			return description;
		}
		public void setDescription(String description) {
			this.description = description;
		}
		public String getAddress() {
			return address;
		}
		public void setAddress(String address) {
			this.address = address;
		}
		public String getCity() {
			return city;
		}
		public void setCity(String city) {
			this.city = city;
		}
		public String getCuisine() {
			return cuisine;
		}
		public void setCuisine(String cuisine) {
			this.cuisine = cuisine;
		}
		public String getImageUrl() {
			return imageUrl;
		}
		public void setImageUrl(String imageUrl) {
			this.imageUrl = imageUrl;
		}
		public String getOwnerEmail() {
			return ownerEmail;
		}
		public void setOwnerEmail(String ownerEmail) {
			this.ownerEmail = ownerEmail;
		}
		
		
	    
}
