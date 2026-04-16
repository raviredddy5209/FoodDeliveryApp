package com.fooddelivery.restaurant.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fooddelivery.restaurant.dto.MenuItemRequestDto;
import com.fooddelivery.restaurant.dto.MenuItemResponseDto;
import com.fooddelivery.restaurant.dto.RestaurantRequestDto;
import com.fooddelivery.restaurant.dto.RestaurantResponseDto;
import com.fooddelivery.restaurant.entity.MenuItem;
import com.fooddelivery.restaurant.entity.Restaurant;
import com.fooddelivery.restaurant.service.RestaurantService;

//Protected: hasRole("RESTAURANT_OWNER") in SecurityConfig
@RestController
@RequestMapping("/api/restaurant")
public class RestaurantController {

	@Autowired private RestaurantService restaurantService;
	
	
	//POST /api/restaurant/create
	@PostMapping("/create")
	public ResponseEntity<Restaurant> createRestaurant(
			@RequestBody RestaurantRequestDto dto,
			Authentication auth) {
		//auth.getName()=owners email ( from JWT via JwtRequestFilter)
		Restaurant restaurant = restaurantService.createRestaurant(dto, auth.getName());
		
		return ResponseEntity.ok(restaurant);
		
	}
	
	//Get /api/restaurant/my
	@GetMapping("/my")
	public ResponseEntity<List<RestaurantResponseDto>> myRestaurants(Authentication auth){
		
		System.out.println("authorization" + auth);
		System.out.println("email" + auth.getName());
		return ResponseEntity.ok(
				restaurantService.getMyRestaurants(auth.getName()));
		//Restaurant → owner (LAZY) → session closed → 💥
		//Restaurant → converted to DTO → only simple fields → ✅ safe JSON
	}
	
	//Put /api/restuarant/{id}/toggle
	@PutMapping("/{restaurantId}/toggle")
	public ResponseEntity<RestaurantResponseDto> toggle(@PathVariable Long restaurantId,
			Authentication auth){
		
		return ResponseEntity.ok(restaurantService.toggleRestaurant(restaurantId, auth.getName()));
	}	
	
	//Post /api/restaurant/{id}/menu
	@PostMapping("/{restaurantId}/menu")
	public ResponseEntity<MenuItem> addMenuItem(@PathVariable Long restaurantId,
			@RequestBody MenuItemRequestDto dto, 
			Authentication auth){
	
		return ResponseEntity.ok(restaurantService.addMenuItem(restaurantId, dto, auth.getName()));
	 
	}
	//GET /API/RESTAURANT/{ID}/MENU (all items incuding UNAVAILABLE)
	@GetMapping("/{restaurantId}/menu")
	public ResponseEntity<List<MenuItemResponseDto>> getMenu(
			@PathVariable Long restaurantId) {
		return ResponseEntity.ok(
				restaurantService.getMenuItems(restaurantId, false));
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
}
