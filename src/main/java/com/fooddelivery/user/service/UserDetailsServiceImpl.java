package com.fooddelivery.user.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.fooddelivery.user.entity.User;
import com.fooddelivery.user.repository.UserRepository;

//Spring Security calls this automatically during authentication
//and during JWT validation in JwtRequestFilter
//loadUserByUsername(email) → loads from DB → returns UserDetails
@Service
public class UserDetailsServiceImpl implements UserDetailsService {
	@Autowired
    private UserRepository userRepository;
	
	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		// TODO Auto-generated method stub
		

        // SQL: SELECT * FROM users WHERE email = ?
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found with email: " + email));
		
		
        // Convert our Role enum → Spring Security GrantedAuthority
        // "ROLE_CUSTOMER" → SimpleGrantedAuthority("ROLE_CUSTOMER")
        // Spring Security uses this for hasRole("CUSTOMER") checks
        
        SimpleGrantedAuthority     authority = new SimpleGrantedAuthority(user.getRole().name());
        
     // Build Spring Security's UserDetails object
        // Spring uses this for password comparison and authority checks

		return org.springframework.security.core.userdetails.User.builder()
				.username(user.getEmail())//email =usernsame
						.password(user.getPassword())//bycrypt hash from db
								.authorities(List.of(authority))//["role_customer"]
								.build();
		
		
	}

}
