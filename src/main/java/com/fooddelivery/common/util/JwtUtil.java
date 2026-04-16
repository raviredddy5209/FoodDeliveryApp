package com.fooddelivery.common.util;
//Handles JWT creation and validation
//JWT = JSON Web Token
//Structure: header.payload.signature
//Example: eyJhbGci....eyJzdWIi....DRTm_qsS...

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
//Handles JWT creation and validation
//JWT = JSON Web Token
//Structure: header.payload.signature
//Example: eyJhbGci....eyJzdWIi....DRTm_qsS...
@Component
public class JwtUtil {
	  @Value("${jwt.secret}")
	private String secret;
	   
	  @Value("${jwt.expiration-ms}")
	private long expirationMs;

	//Build SecretKey from the String in application.proiperties
	//Used to sign and verify JWT signature
	private SecretKey getSigningKey() {
		return Keys.hmacShaKeyFor(secret.getBytes());
	}

	//Generate Token
	//called after succesful login
	//creates jwt containing email(sub),roles,isssuedtime,expirytime
	public  String   generateToken(UserDetails userDetails) {
		Map<String,Object> claims = new HashMap<>();

		// Store user's roles in the token
		// This way frontend and backend can read role without DB call
		claims.put("roles", userDetails.getAuthorities());

		return  Jwts.builder()
				.claims(claims)
				.subject(userDetails.getUsername())//email goes here
				.issuedAt(new Date())				//current time
				.expiration(new Date(System.currentTimeMillis() + expirationMs))
				.signWith(getSigningKey())		//sign with secret
				.compact();				//build the final String



	}

	//Extract EMAIL FROM TOKEN
	//Decodes the JWT and reads the sub (subject) field
	//called in JWTRequestFiter on every request
	public String extractUsername(String token) {
		return extractAllClaims(token).getSubject();
	}

	// Validate Token
	//checks 1. email in token matches UserDetails email
	//2. token has not expired
	public boolean validateToken(String token , UserDetails userDetails) {
		final String  username =extractUsername(token);
		return username.equals(userDetails.getUsername())&& !isTokenExpired(token); 
	}

	private boolean isTokenExpired(String token) {
		// TODO Auto-generated method stub
		return extractAllClaims(token).getExpiration().before(new Date());

	}

	// Parse the JWT and extract all claims (the payload part)
	private Claims extractAllClaims(String token) {
		// TODO Auto-generated method stub
		return Jwts.parser()
				.verifyWith(getSigningKey())
				.build()
				.parseSignedClaims(token)
				.getPayload();
	}



}
