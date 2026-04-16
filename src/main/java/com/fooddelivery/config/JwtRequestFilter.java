package com.fooddelivery.config;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.fooddelivery.common.util.JwtUtil;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

//Runs on EVERY HTTP request — BEFORE any controller
//Reads JWT from Authorization header
//Validates it → sets user authentication in SecurityContext
//Controller gets Authentication auth → auth.getName() = email
@Component
public class JwtRequestFilter extends OncePerRequestFilter {

	

    @Autowired
    private UserDetailsService userDetailsService;
    // Spring injects UserDetailsServiceImpl here (our @Service)

    @Autowired
    private JwtUtil jwtUtil;
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		// TODO Auto-generated method stub
		
		//step 1 Read Authorization header
		
		final String authHeader= request.getHeader("Authorization");
		 // Value: "Bearer eyJhbGciOiJIUzUxMiJ9..."
        // null if no token sent (public endpoints)

		
		String email = null; 	 	
		String jwt = null;
		
		//extract jwt from header
		if(authHeader != null && authHeader.startsWith("Bearer")) {
			jwt = authHeader.substring(7);
			 // "Bearer eyJhbGci..." → removes "Bearer " (7 chars) → "eyJhbGci..."
			
			try {
			email =jwtUtil.extractUsername(jwt);	
			//Decodes jwt .reads sub field returns email
			} catch(Exception e) {
				
				   // Invalid or expired token → email stays null
                // Filter continues but user won't be authenticated
                System.out.println("JWT parsing failed: " + e.getMessage());
            }
		}
		
		
		
		// ── Step 3: Validate and set authentication ───────────────────
        // Only proceed if:
        // - We extracted an email from token
        // - SecurityContext doesn't already have auth (prevent double-processing)
		
		if(email !=null && 
				SecurityContextHolder.getContext().getAuthentication() == null) {
			

            // Load user from DB by email
            // SQL: SELECT * FROM users WHERE email = ?
			UserDetails userDetails = userDetailsService.loadUserByUsername(email);
			
			if(jwtUtil.validateToken(jwt, userDetails)) {
				//token is valid  - create authentication object
				
				UsernamePasswordAuthenticationToken authToken= new UsernamePasswordAuthenticationToken(
						userDetails,
						null,
						userDetails.getAuthorities() // authorities = ["ROLE_CUSTOMER"] 
						);
				authToken.setDetails(
						new  WebAuthenticationDetailsSource().buildDetails(request));
				
				// ── Put in SecurityContext ─────────────────────────────
                // This marks this request as AUTHENTICATED
                // Controller can now use: Authentication auth
                // auth.getName() = email
                // SecurityConfig's hasRole() checks this context
				SecurityContextHolder.getContext().setAuthentication(authToken);
			}
		}
		//4. Pass to next filter or controller
		chain.doFilter(request,response);
		
	}

	
}
