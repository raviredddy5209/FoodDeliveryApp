package com.fooddelivery.user.entity;
 
import com.fooddelivery.common.enums.Role;
import jakarta.persistence.*;
import java.time.LocalDateTime;

// Maps to 'users' table in MySQL
// One table holds ALL user types (customer, restaurant owner, delivery, admin)
// Role field determines what each user can do
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // MySQL AUTO_INCREMENT — id assigned automatically on INSERT
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    // unique = true → MySQL creates UNIQUE INDEX on email column
    // Email is used as username for JWT login
    private String email;

    @Column(nullable = false)
    // Stored as BCrypt hash — never plain text
    // $2a$10$xyz... format — 60 characters always
    private String password;

    @Column
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    // EnumType.STRING stores "ROLE_CUSTOMER" in DB (not 0, 1, 2)
    // Safer — if enum order changes, data stays correct
    private Role role;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(nullable = false)
    // Admin can deactivate users without deleting them
    private boolean isActive = true;

    // ── Constructors ──────────────────────────────────────────────────
    public User() {}

    public User(String name, String email, String password, String phone, Role role) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.role = role;
    }

    // ── Getters and Setters ───────────────────────────────────────────
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
}