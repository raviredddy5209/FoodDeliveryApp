package com.fooddelivery.delivery.service;

import java.time.LocalDateTime;
import java.util.List;

import org.apache.coyote.BadRequestException;
import org.hibernate.query.assignment.Assignment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fooddelivery.common.enums.OrderStatus;
import com.fooddelivery.delivery.dto.DeliveryAssignmentDto;
import com.fooddelivery.delivery.entity.DeliveryAssignment;
import com.fooddelivery.delivery.repository.DeliveryAssignmentRepository;
import com.fooddelivery.exception.ResourceNotFoundException;
import com.fooddelivery.order.dto.OrderResponseDto;
import com.fooddelivery.order.entity.Order;
import com.fooddelivery.order.repository.OrderItemRepository;
import com.fooddelivery.order.repository.OrderRepository;
import com.fooddelivery.order.service.OrderService;
import com.fooddelivery.user.entity.User;
import com.fooddelivery.user.repository.UserRepository;

@Service
public class DeliveryService {
	@Autowired private DeliveryAssignmentRepository assignmentRepository;
    @Autowired private OrderRepository orderRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private OrderService orderService;
    @Autowired private OrderItemRepository orderItemRepository;
  //GET AVAILABLE ORDERS
	//delivery partners see READY orders they can pick up
	 /*@Transactional
	public List<OrderResponseDto> getAvailableOrders(){
		return orderService.getReadyorders();
	}
	*/ 
	 public List<OrderResponseDto> getReadyorders() {
		    return orderRepository.findReadyOrdersDto(OrderStatus.READY);
		}
	 
	 
	
	//Accept Delivery
	//Delivery Partner clicks "Accept" on an order
	@Transactional
	public DeliveryAssignment acceptDelivery(Long orderId, String partnerEmail) {
		
		Order order = orderRepository.findById(orderId)
				.orElseThrow(() -> new ResourceNotFoundException(
						"Order not found" + orderId));
				
		
		
		
		if(order.getStatus() !=OrderStatus.READY) {
			throw new com.fooddelivery.exception.BadRequestException(
					"order is not ready for pickup, status" + order.getStatus());
		}
		
		
		
		//prevent two partners from accepting same order
		if(assignmentRepository.existsByOrderId(orderId)) {
			throw new com.fooddelivery.exception.BadRequestException("This order has alereasy accepted by another partner");
		}
		
		
		User partner = userRepository.findByEmail(partnerEmail)
				.orElseThrow(() -> new ResourceNotFoundException(
						"Delivery partner  not found"));
		DeliveryAssignment assignment = new DeliveryAssignment();
		assignment.setOrder(order);
		assignment.setDeliveryPartner(partner);
		assignment.setAcceptedAt(LocalDateTime.now());
		
		DeliveryAssignment saved = assignmentRepository.save(assignment);
		
		//update order status to pickedup
		
		// This also pushes websocket to customer
		orderService.updateStatus(orderId, OrderStatus.PICKED_UP, partnerEmail);
		return saved;
		
		 
	}
	
	
	
	//MARK DELIVERED
	@Transactional
	public void markDelivered(Long orderId, String partnerEmail) {
		
		DeliveryAssignment assignment = assignmentRepository.findByOrderId(orderId)
				.orElseThrow(() -> new com.fooddelivery.exception.BadRequestException(
						"No deivery assignment for order" + orderId));
	
	
	//only the assigned partner can mark it delivered
	assignment.setDeliveredAt(LocalDateTime.now());
	assignmentRepository.save(assignment);
	
	//update order status ->pushes websocket to customer
	orderService.updateStatus(orderId, OrderStatus.DELIVERED, partnerEmail);
	
	}
	
	//get my assignments
/*	public List<DeliveryAssignment>  getMyAssignments(String partnerEmail){
		User partner = userRepository.findByEmail(partnerEmail)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
		return assignmentRepository.findByDeliveryPartnerId(partner.getId());
	} */
	//Alternate method to above to fix lazy crash
	public List<DeliveryAssignmentDto> getMyAssignments(String partnerEmail){

	    User partner = userRepository.findByEmail(partnerEmail)
	            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

	    List<DeliveryAssignment> assignments =
	            assignmentRepository.findMyAssignments(partner.getId());
	    //returns DeliveryAssignment entities WITHOUT JOIN FETCH
	    
	    //WHY THIS CAUSES YOUR ERROR

/**These are LAZY-loaded by default:

a.getOrder() → lazy proxy
order.getCustomer() → lazy proxy
order.getRestaurant() → lazy proxy

So when Jackson tries to convert to JSON:
f DTO touches nested entity → ALWAYS use JOIN FETCH OR DTO query
👉 it tries to open these proxies
👉 but session is already closed
👉 💥 LazyInitializationExceptio */
	    //You are loading only the main entity, but not pre-loading its related (nested) entities from the database.
	    return assignments.stream()
	            .map(a -> {
	                DeliveryAssignmentDto dto = new DeliveryAssignmentDto();

	                dto.setAssignmentId(a.getId());
	                dto.setOrderId(a.getOrder().getId());
	                dto.setOrderStatus(a.getOrder().getStatus());
	                dto.setCustomerName(a.getOrder().getCustomer().getName());
	                dto.setRestaurantName(a.getOrder().getRestaurant().getName());
	                dto.setTotalAmount(a.getOrder().getTotalAmount());
	                dto.setDeliveryAddress(a.getOrder().getDeliveryAddress());
	                dto.setAcceptedAt(a.getAcceptedAt());

	                return dto;
	            })
	            .toList();
	}
	
	
	
	
	
	
	
	
	
	
	
}
