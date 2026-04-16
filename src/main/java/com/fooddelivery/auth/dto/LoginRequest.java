package com.fooddelivery.auth.dto;
 

//Frontend sends this JSON on login:
//{ "email": "q@gmail.com", "password": "1234" }
//@RequestBody in controller maps JSON → this object
public class LoginRequest {
 private String email;
 private String password;

 public LoginRequest() {}

 public String getEmail() { return email; }
 public void setEmail(String email) { this.email = email; }
 public String getPassword() { return password; }
 public void setPassword(String password) { this.password = password; }
}