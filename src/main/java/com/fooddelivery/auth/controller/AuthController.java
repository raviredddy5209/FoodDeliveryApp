package com.fooddelivery.auth.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fooddelivery.auth.dto.LoginRequest;
import com.fooddelivery.auth.dto.RegisterRequest;
import com.fooddelivery.auth.service.AuthService;
///api/auth/** is PUBLIC — no JWT required
//(configured in SecurityConfig)
//This is correct — you need a way to login without a token
@RestController
@RequestMapping("api/auth")
public class AuthController {

	@Autowired
	private AuthService authService;
	
	 // POST /api/auth/login
    // Body: { "email": "...", "password": "..." }
    // Returns: "Bearer eyJhbGci..."
	
 @PostMapping("/login")
 public ResponseEntity<String>  login(@RequestBody LoginRequest req){
	    // @RequestBody reads JSON from request body → maps to LoginRequest
	 String token = authService.login(req);
	 return ResponseEntity.ok(token);
	 
 }
 // POST /api/auth/register
 // Body: { "name":"...", "email":"...", "password":"...",
 //         "phone":"...", "role":"ROLE_CUSTOMER" }
 // Returns: JWT token (auto-login after register)
	
	@PostMapping("/register")
	public ResponseEntity<String>  register(@RequestBody RegisterRequest req){
		String token = authService.register(req);
		return ResponseEntity.ok(token);
	}
	
	
}
