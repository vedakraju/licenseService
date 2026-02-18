package com.example.licenseService.service;

import com.example.licenseService.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.function.Function;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    private final String SECRET_KEY = "MyUltraSecureSuperJWTKey1234567890!";

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject); // 'sub' claim = username
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token) && hasAdminAuthority(userDetails));
    }

    public boolean hasAdminAuthority(UserDetails userDetails) {
        for (GrantedAuthority authority : userDetails.getAuthorities()) {
            System.out.println("Authority: " + authority.getAuthority());
            if (authority.getAuthority().equals("ROLE_ADMIN")) {
                return true;
            }
        }
        return false;
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder().setSigningKey(getSignInKey()).build().parseClaimsJws(token).getBody();
    }

    private Key getSignInKey() {
        byte[] keyBytes = SECRET_KEY.getBytes(StandardCharsets.UTF_8);
        System.out.println("JWT Key: " + SECRET_KEY);
        System.out.println("JWT Key Length: " + SECRET_KEY.getBytes(StandardCharsets.UTF_8).length + " bytes");
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(User user) {
        System.out.println("Generating token for: " + user.getUsername());
        return Jwts.builder()
                   .setSubject(user.getUsername())
                   .claim("role", user.getRole())
                   .setIssuedAt(new Date())
                   .setExpiration(Date.from(Instant.now().plus(1, ChronoUnit.DAYS)))
                   .signWith(SignatureAlgorithm.HS256, getSignInKey())
                   .compact();
    }

}
