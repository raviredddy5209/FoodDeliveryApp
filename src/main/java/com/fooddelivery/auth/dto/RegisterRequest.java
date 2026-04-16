package com.fooddelivery.auth.dto;

import com.fooddelivery.common.enums.Role;

// Frontend sends this JSON on registration:
// { "name":"Rahul", "email":"q@gmail.com", "password":"1234",
//   "phone":"9999999999", "role":"ROLE_CUSTOMER" }
public class RegisterRequest {
    private String name;
    private String email;
    private String password;
    private String phone;
    private Role role; // which type of user is registering

    public RegisterRequest() {}

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
}