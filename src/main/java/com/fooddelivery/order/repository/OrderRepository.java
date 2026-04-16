package com.fooddelivery.order.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.fooddelivery.common.enums.OrderStatus;
import com.fooddelivery.delivery.entity.DeliveryAssignment;
import com.fooddelivery.order.dto.OrderResponseDto;
import com.fooddelivery.order.entity.Order;

@Repository
public interface OrderRepository extends JpaRepository<Order,Long>{
    // Customer's order history — newest first
	List<Order> findByCustomerIdOrderByCreatedAtDesc(Long customerId); 
	
	//Restaurant sees all its orders - newest first
	List<Order> findByRestaurantIdOrderByCreatedAtDesc(Long restaurantId);
	
	//Restaurant filters by status(Eg All placed Orders)
	List<Order> findByRestaurantIdAndStatus(Long restaurantId, OrderStatus status);
	

	@Query("""
			SELECT o FROM Order o
			JOIN FETCH o.customer
			JOIN FETCH o.restaurant
			WHERE o.restaurant.id = :restaurantId
			ORDER BY o.createdAt DESC
			""")
			List<Order> findOrdersWithRelations(Long restaurantId);
	
	
	@Query("""
			SELECT o FROM Order o
			JOIN FETCH o.customer
			JOIN FETCH o.restaurant
			WHERE o.restaurant.id = :restaurantId
			AND (:status IS NULL OR o.status = :status)
			""")
			List<Order> findOrdersWithRelations(Long restaurantId, OrderStatus status);
	
	
    // Delivery partners see all READY orders (available for pickup)
	List<Order>  findByStatus(OrderStatus status);
	
	//Admin List all orders newet first
	List<Order> findAllByOrderByCreatedAtDesc();
	
	//Total revenue from deklivered  orders
	@Query("SELECT  COALESCE(SUM(o.totalAmount), 0)  FROM    Order o " + "WHERE o.status='DELIVERED'")
	Double sumDeliveredRevenue();
	
	
	//(BEST WITHOUT JOIN FETCH): DTO QUERY (PROJECTION)

//Instead of loading entities, directly load DTO.
	@Query("""
			SELECT new com.fooddelivery.order.dto.OrderResponseDto(
			    o.id,
			    o.customer.name,
			    o.customer.email,
			    o.restaurant.name,
			    o.deliveryAddress,
			    o.notes,
			    o.status,
			    o.totalAmount,
			    o.createdAt,
			    o.deliveredAt
			)
			FROM Order o
			WHERE o.status = :status
			""")
			List<OrderResponseDto> findReadyOrdersDto(OrderStatus status);
	
	
	
	//***************************
	@Query("""
		    SELECT new com.fooddelivery.order.dto.OrderResponseDto(
		        o.id,
		        o.customer.name,
		        o.customer.email,
		        o.restaurant.name,
		        o.deliveryAddress,
		        o.notes,
		        o.status,
		        o.totalAmount,
		        o.createdAt,
		        o.deliveredAt
		    )
		    FROM Order o
		    ORDER BY o.createdAt DESC
		""")
		List<OrderResponseDto> findAllOrdersDto();


}
 