package com.fooddelivery.user.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.fooddelivery.common.enums.Role;
import com.fooddelivery.user.entity.User;
//JpaRepository<User, Long>:
//User = entity type
//Long = primary key type
//Gives us: save(), findById(), findAll(), delete(), count() for free
@Repository
public interface UserRepository extends JpaRepository<User , Long>{

	
	 // Spring Data JPA generates SQL from method name automatically:
    // SELECT * FROM users WHERE email = ?
    Optional<User> findByEmail(String email);


   // SELECT * FROM users WHERE role = ?
    	    // Used by admin to list all delivery partners or customers
    	    List<User> findByRole(Role role);

    	    // SELECT * FROM users WHERE email = ? AND is_active = ?
    	    Optional<User> findByEmailAndIsActive(String email, boolean isActive);

    	    // Check if email already exists before registering
    	    // SELECT COUNT(*) > 0 FROM users WHERE email = ?
    	    boolean existsByEmail(String email);

}
