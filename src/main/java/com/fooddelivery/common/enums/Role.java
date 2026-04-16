package com.fooddelivery.common.enums;

//4 types of users in the system
//Each role gets different API access (enforced in SecurityConfig)
//ROLE_ prefix required by Spring Security's hasRole() method
public enum Role {
	ROLE_CUSTOMER,            //Places Orders,tracks delivery
	ROLE_RESTAURANT_OWNER,	//manages restaurant,menu,accepts orders
	ROLE_DELIVERY_PARTNER,	//accepts and deliver orders
	ROLE_ADMIN 				//sees everything,analytics
	
	
}
