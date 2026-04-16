package com.fooddelivery.user.dto; 
import com.fooddelivery.common.enums.Role;
// What we return to frontend about a user
// We NEVER return the password — this DTO excludes it
// Used in admin user listing
public class UserResponseDto {

    private Long id;
    private String name;
    private String email;
    private String phone;
    private Role role;
    private boolean isActive;

    // Constructor from User entity
    public UserResponseDto(Long id, String name, String email,
                           String phone, Role role, boolean isActive) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.role = role;
        this.isActive = isActive;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public Role getRole() { return role; }
    public boolean isActive() { return isActive; }
}