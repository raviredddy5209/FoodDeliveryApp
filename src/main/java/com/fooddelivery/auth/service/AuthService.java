package com.fooddelivery.auth.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.fooddelivery.auth.dto.LoginRequest;
import com.fooddelivery.auth.dto.RegisterRequest;
import com.fooddelivery.common.util.JwtUtil;
import com.fooddelivery.exception.BadRequestException;
import com.fooddelivery.user.entity.User;
import com.fooddelivery.user.repository.UserRepository;
@Service
public class AuthService {


    @Autowired private AuthenticationManager authenticationManager;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtUtil jwtUtil;
	
	//Login flow
	// 1. authenticationmanager.authrnticate() triggers spring security
	//2. spring cals userDetailsserviceImpl.loadByUsername(email)
	//springcalls Bcrypt.matches(typedpassword, dbHash)
	//if matches -> Authentication object returned
	//jwtutil generates token -> returned to frontend
	public String login(LoginRequest req) {
        // This line does ALL the authentication work
        // Throws BadCredentialsException if email/password wrong
        Authentication auth = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(
                        req.getEmail(),    // username
                        req.getPassword()  // plain text — Spring compares with hash
                )
        );
        // auth.getPrincipal() = the UserDetails object from loadUserByUsername
		UserDetails userDetails = (UserDetails) auth.getPrincipal();		
		
		// Generate jwt token containing email + role
		String token =jwtUtil.generateToken(userDetails);
		//Return with "Bearer " prefix
        // Frontend stores: localStorage.setItem('fd_token', "Bearer eyJ...")
        return "Bearer " + token;
		 
		
	}
	
	// ── REGISTER ──────────────────────────────────────────────────────
    // Flow:
    // 1. Check email not already registered
    // 2. Hash password with BCrypt
    // 3. Save user to DB
    // 4. Auto-login → return JWT token
	
	public String register(RegisterRequest req) {
		
		
		//check dupicate mail
		
		if(userRepository.existsByEmail(req.getEmail())) {
			throw new BadRequestException("Email aready requested" + req.getEmail());
		}
		
		//create user entity
		User user = new User();
		user.setName(req.getName());
		user.setEmail(req.getEmail());
		user.setPhone(req.getPhone());
		user.setRole(req.getRole());
		
		// Hash password BEFORE saving
        // "mypassword" → "$2a$10$xyz..." (BCrypt, 60 chars, one-way)
        // BCrypt never stores plain text — cannot be reversed
		
		user.setPassword(passwordEncoder.encode(req.getPassword()));   // SQL: INSERT INTO users (name, email, password, phone, role, ...)
		userRepository.save(user);
		
		//Auto login after register - saves register from logging again 
		
		
		LoginRequest loginReq = new LoginRequest();
		loginReq.setEmail(req.getEmail());
		loginReq.setPassword(req.getPassword());
		return login(loginReq);
		
		
	}
	
	
	 
}
