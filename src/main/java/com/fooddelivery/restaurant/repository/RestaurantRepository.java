package com.fooddelivery.restaurant.repository;

import com.fooddelivery.restaurant.dto.RestaurantResponseDto;
import com.fooddelivery.restaurant.entity.Restaurant;
import com.fooddelivery.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    // SELECT * FROM restaurants WHERE owner_id = ?
    // Used by restaurant owner to see their own restaurants
    List<Restaurant> findByOwner(User owner);

    // SELECT * FROM restaurants WHERE city = ?
    List<Restaurant> findByCity(String city);

    
    List<Restaurant> findByIsOpenTrue();
    
    // SELECT * FROM restaurants WHERE city = ? AND is_open = true
   List<Restaurant> findByCityAndIsOpen(String city, boolean isOpen);

    // SELECT * FROM restaurants WHERE LOWER(name) LIKE LOWER('%?%')
    List<Restaurant> findByNameContainingIgnoreCase(String name);
    
    Optional<Restaurant> findByIdAndOwnerEmail(Long id, String email);
 //service maps dto or repository returns dto
    @Query("""
    		SELECT new com.fooddelivery.restaurant.dto.RestaurantResponseDto(
    		    r.id,
    		    r.name,
    		    r.description,
    		    r.address,
    		    r.city,
    		    r.cuisine,
    		    r.imageUrl,
    		    r.owner.email,
    		    r.isOpen
    		)
    		FROM Restaurant r
    		WHERE (:city IS NULL OR r.city = :city)
    		AND r.isOpen = true
    		""")
    		List<RestaurantResponseDto> fetchRestaurants(String city); 
    
    
    @Query("""
    	    SELECT new com.fooddelivery.restaurant.dto.RestaurantResponseDto(
    	        r.id,
    	        r.name,
    	        r.description,
    	        r.address,
    	        r.city,
    	        r.cuisine,
    	        r.imageUrl,
    	        o.email,
    	        r.isOpen
    	    )
    	    FROM Restaurant r
    	    LEFT JOIN r.owner o
    	""")
    	List<RestaurantResponseDto> findAllRestaurantsDto();
    
    
}