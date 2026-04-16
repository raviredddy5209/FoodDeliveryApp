package com.fooddelivery.delivery.dto;
import com.fooddelivery.common.enums.OrderStatus;
import java.time.LocalDateTime;

public class DeliveryAssignmentDto {

    private Long assignmentId;

    // Order details
    private Long orderId;
    private OrderStatus orderStatus;
    private Double totalAmount;

    // Customer info (for delivery partner screen)
    private String customerName;
    private String customerPhone;
    private String deliveryAddress;

    // Restaurant info
    private String restaurantName;
    private String restaurantAddress;

    // Delivery partner info
    private String partnerName;
    private String partnerEmail;

    // Tracking timestamps
    private LocalDateTime acceptedAt;
    private LocalDateTime pickedUpAt;
    private LocalDateTime deliveredAt;

    // Constructors
    public DeliveryAssignmentDto() {}

    public DeliveryAssignmentDto(Long assignmentId,
                                 Long orderId,
                                 OrderStatus orderStatus,
                                 Double totalAmount,
                                 String customerName,
                                 String customerPhone,
                                 String deliveryAddress,
                                 String restaurantName,
                                 String restaurantAddress,
                                 String partnerName,
                                 String partnerEmail,
                                 LocalDateTime acceptedAt,
                                 LocalDateTime pickedUpAt,
                                 LocalDateTime deliveredAt) {

        this.assignmentId = assignmentId;
        this.orderId = orderId;
        this.orderStatus = orderStatus;
        this.totalAmount = totalAmount;
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.deliveryAddress = deliveryAddress;
        this.restaurantName = restaurantName;
        this.restaurantAddress = restaurantAddress;
        this.partnerName = partnerName;
        this.partnerEmail = partnerEmail;
        this.acceptedAt = acceptedAt;
        this.pickedUpAt = pickedUpAt;
        this.deliveredAt = deliveredAt;
    }

    // Getters and Setters

    public Long getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(Long assignmentId) {
        this.assignmentId = assignmentId;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public OrderStatus getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(OrderStatus orderStatus) {
        this.orderStatus = orderStatus;
    }

    public Double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public void setRestaurantName(String restaurantName) {
        this.restaurantName = restaurantName;
    }

    public String getRestaurantAddress() {
        return restaurantAddress;
    }

    public void setRestaurantAddress(String restaurantAddress) {
        this.restaurantAddress = restaurantAddress;
    }

    public String getPartnerName() {
        return partnerName;
    }

    public void setPartnerName(String partnerName) {
        this.partnerName = partnerName;
    }

    public String getPartnerEmail() {
        return partnerEmail;
    }

    public void setPartnerEmail(String partnerEmail) {
        this.partnerEmail = partnerEmail;
    }

    public LocalDateTime getAcceptedAt() {
        return acceptedAt;
    }

    public void setAcceptedAt(LocalDateTime acceptedAt) {
        this.acceptedAt = acceptedAt;
    }

    public LocalDateTime getPickedUpAt() {
        return pickedUpAt;
    }

    public void setPickedUpAt(LocalDateTime pickedUpAt) {
        this.pickedUpAt = pickedUpAt;
    }

    public LocalDateTime getDeliveredAt() {
        return deliveredAt;
    }

    public void setDeliveredAt(LocalDateTime deliveredAt) {
        this.deliveredAt = deliveredAt;
    }
}