package com.fooddelivery.restaurant.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fooddelivery.exception.BadRequestException;
import com.fooddelivery.exception.ResourceNotFoundException;
import com.fooddelivery.exception.UnauthorizedException;
import com.fooddelivery.restaurant.dto.MenuItemRequestDto;
import com.fooddelivery.restaurant.dto.MenuItemResponseDto;
import com.fooddelivery.restaurant.dto.RestaurantRequestDto;
import com.fooddelivery.restaurant.dto.RestaurantResponseDto;
import com.fooddelivery.restaurant.entity.MenuItem;
import com.fooddelivery.restaurant.entity.Restaurant;
import com.fooddelivery.restaurant.repository.MenuItemRepository;
import com.fooddelivery.restaurant.repository.RestaurantRepository;
import com.fooddelivery.user.entity.User;
import com.fooddelivery.user.repository.UserRepository;
@Service
public class RestaurantService {

	@Autowired private RestaurantRepository restaurantRepository;
	@Autowired private UserRepository userRepository;
	@Autowired private MenuItemRepository menuItemRepository;
	
	//CREATE RESTAURANT
	
	public Restaurant createRestaurant(RestaurantRequestDto dto, String ownerEmail) {
		
		
		//Get the logged in owner fromDB 
		User owner = userRepository.findByEmail(ownerEmail)
				.orElseThrow(() -> new ResourceNotFoundException(
						"User not found " + ownerEmail));
						
		
		Restaurant restaurant =new Restaurant();
		restaurant.setName(dto.getName());
		restaurant.setDescription(dto.getDescription());
		restaurant.setAddress(dto.getAddress());
		restaurant.setCity(dto.getCity());
		restaurant.setCuisine(dto.getCuisine());
		restaurant.setImageUrl(dto.getImageUrl());
		restaurant.setOwner(owner);
		//owner_id column in DB=owner.getId();		
		
	return restaurantRepository.save(restaurant);
	//SQ insert into restaurants (name , addrees, city,owner_id,......)
		
	}
	/*
	//GET MY RESTAURANTS
	public List<Restaurant> getMyRestaurants(String ownerEmail){
		
		System.out.println("Get my restaurants entered");
		
		User owner = userRepository.findByEmail(ownerEmail)
		.orElseThrow(() -> new ResourceNotFoundException("User not found"));
		System.out.println("owner is" + ownerEmail);
		
		return restaurantRepository.findByOwner(owner);
	 Restaurants are fetched from DB
owner is LAZY proxy (not loaded yet)

Then you do:

r.getOwner().getEmail()

👉 Now Hibernate tries to fetch owner
👉 But session is closed
👉 💥 no session error
	}*/
	//instead of returning restaurant convert to dto
	
	public List<RestaurantResponseDto> getMyRestaurants(String ownerEmail){
		
		User owner = userRepository.findByEmail(ownerEmail)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
				System.out.println("owner is" + ownerEmail);
				
				return restaurantRepository.findByOwner(owner)
						.stream()
						.map(r -> new RestaurantResponseDto(						
						r.getId(),
						r.getName(),
						r.getDescription(),
						r.getAddress(),
						r.getCity(),
						r.getCuisine(),
						r.getImageUrl(),
						ownerEmail,//safe now Never access LAZY relations in DTO mapping unless inside transaction
						r.isOpen()))
						.toList();
	}
	
	
	
	
	//TOGGLE OPEN CLOSE
	
	public RestaurantResponseDto toggleRestaurant(Long restaurantId, String ownerEmail) {
		
		/*Restaurant restaurant = restaurantRepository.findById(restaurantId)
				.orElseThrow(() -> new ResourceNotFoundException("Restaurant not found " + restaurantId));*/
		
		

	    Restaurant restaurant = restaurantRepository
	            .findByIdAndOwnerEmail(restaurantId, ownerEmail)
	            .orElseThrow(() -> new ResourceNotFoundException(
	                    "Restaurant not found or not owned by user"));
		
		
		//security check - only owner can toggle their restaurant
	/*	if(!restaurant.getOwner().getEmail().equals(ownerEmail)) {
			
			throw new UnauthorizedException("Yopu dont own this restaurant");
			owner is LAZY
		restaurant.getOwner() → returns proxy
		.getEmail() → tries DB fetch
		session closed → 💥 no session → 500
		No getOwner() call 
		No lazy loading issue 
		Security handled at DB level 
			
		}*/
		
		restaurant.setOpen(!restaurant.isOpen());
		 restaurantRepository.save(restaurant);
		return  new RestaurantResponseDto(
				restaurant.getId(),
				restaurant.getName(),
				restaurant.getDescription(),
				restaurant.getAddress(),
				restaurant.getCity(),
				restaurant.getCuisine(),
				restaurant.getImageUrl(),
				ownerEmail,
				restaurant.isOpen()
				);
		
	 
		
	}
	
	
	//ADD MENU ITEM
	@Transactional
	public MenuItem addMenuItem(Long restaurantId , MenuItemRequestDto dto, String OwnerEmail)
	{
		
		Restaurant restaurant = restaurantRepository.findById(restaurantId)
				.orElseThrow(() -> new ResourceNotFoundException("Restaurant Not Found" + restaurantId));
		
		
		
		//SECURITY ONLY OWNER CAN ADD ITEMS TO THEIR RESTAURANT
		if(!restaurant.getOwner().getEmail().equals(OwnerEmail)) {
			throw new UnauthorizedException("You dont own this restaurant");
		}
		
		
		if(dto.getPrice() == null  ||  dto.getPrice() <=0) {
			
			throw new BadRequestException("Price must be greater than 0");
		}
		MenuItem item = new MenuItem();
		item.setName(dto.getName());
		item.setDescription(dto.getDescription());
		item.setPrice(dto.getPrice());
		item.setCategory(dto.getCategory());
		item.setImageUrl(dto.getImageUrl());
		item.setRestaurant(restaurant);
		//retsurant_id column = restaurant.getid();
		return menuItemRepository.save(item);
		//SQL INSERT INTO menu_items (name, price , restasurant_id/......)
	  
	}
	  
		//GET MENU
	public List<MenuItemResponseDto> getMenuItems(Long restaurantId , boolean availableOnly){
		
		//Controller → Service → Entity → DTO → Response  
		//Controller
		 //  ↓
		 //  Service
		    //  ↓
		 //  Repository
		   //   ↓
		//   Entity (DB)
		//      ↓
		//   DTO (API response)
		List<MenuItem> items;

		if(availableOnly) {
			items =  menuItemRepository.findByRestaurantIdAndIsAvailable(restaurantId, true);
			
		}else {
		items =  menuItemRepository.findByRestaurantId(restaurantId);
		}
		
		return  items.stream()
				.map(m -> new MenuItemResponseDto(
						m.getId(),
						m.getName(),
						m.getDescription(),
						m.getPrice(),
						m.getCategory(),
						m.isAvailable()
						))
				.toList();
		
	}
	//No entity should leave the service layer
	// GET ALL RESTAURANTS (FOR CUSTOMERS)
	public List<RestaurantResponseDto> fetchRestaurants(String city){

		return restaurantRepository.fetchRestaurants(city);
		
	}/*
	No entity exposure
 No lazy loading possible
 No session issues
 No mapping code in service
 Faster DB queries
 Clean architecture
	*/
		
		/*	
		 List<Restaurant> restaurants;
		 
		if(city !=null && !city.isBlank()) {
			restaurants =  restaurantRepository.findByCityAndIsOpen(city, true);
		}else {
			/*findAll() returns FULL ENTITY GRAPH, including:

				owner (LAZY)
				menuItems (LAZY)
			other relationships

		Even though you do DTO mapping later, Hibernate may still:

 				initialize proxies during iteration
 				trigger lazy loading outside session
				crash with LazyInitializationException
			 * */
	//	restaurants = restaurantRepository.findByIsOpenTrue();
		
		 
	/**	return restaurants.stream()
				.map(m ->  {
					RestaurantResponseDto dto= new  RestaurantResponseDto();
				
					dto.setId(m.getId());
					dto.setName(m.getName());
					dto.setCity(m.getCity());
					dto.setCuisine(m.getCuisine());
					dto.setOpen(m.isOpen());
					 
					//// SAFE null check (prevents lazy crash)
					dto.setOwnerEmail(

							m.getOwner() !=null ? m.getOwner().getEmail() : null
									);
					return dto;
					
			 
	})
				.toList();**/
	
	 
}

