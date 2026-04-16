package com.fooddelivery.delivery.repository;

import com.fooddelivery.delivery.entity.DeliveryAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeliveryAssignmentRepository
        extends JpaRepository<DeliveryAssignment, Long> {

    // Find assignment for a specific order
    // Used to update timestamps (pickedUpAt, deliveredAt)
    Optional<DeliveryAssignment> findByOrderId(Long orderId);

    // All assignments for a delivery partner
    List<DeliveryAssignment> findByDeliveryPartnerId(Long partnerId);

    // Check if order already has an assignment
    boolean existsByOrderId(Long orderId);
    
	@Query("""
			SELECT a FROM DeliveryAssignment a
			JOIN FETCH a.order o
			JOIN FETCH o.customer
			JOIN FETCH o.restaurant
			JOIN FETCH a.deliveryPartner
			WHERE a.deliveryPartner.id = :partnerId
			""")
			List<DeliveryAssignment> findMyAssignments(Long partnerId);
}