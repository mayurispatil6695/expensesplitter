//package com.example.splitwise.config;
//
//import io.jsonwebtoken.*;
//import io.jsonwebtoken.security.Keys;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Component;
//
//import javax.crypto.SecretKey;
//import java.util.Date;
//
//@Component
//public class JwtUtil {
//
//    @Value("${jwt.secret}")
//    private String jwtSecret;
//
//    @Value("${jwt.expirationMs}")
//    private long jwtExpirationMs;
//
//    private SecretKey getSigningKey() {
//        // Key length depends on algorithm; HS256 expects 256-bit key; use SecretKey from secret bytes
//        return Keys.hmacShaKeyFor(jwtSecret.getBytes());
//    }
//
//    public String generateToken(String userId) {
//        Date now = new Date();
//        Date exp = new Date(now.getTime() + jwtExpirationMs);
//        return Jwts.builder()
//                .setSubject(userId)
//                .setIssuedAt(now)
//                .setExpiration(exp)
//                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
//                .compact();
//    }
//
//    public String getUserIdFromJwt(String token) {
//        Claims claims = Jwts.parserBuilder()
//                .setSigningKey(getSigningKey())
//                .build()
//                .parseClaimsJws(token)
//                .getBody();
//        return claims.getSubject();
//    }
//
//    public boolean validateJwt(String token) {
//        try {
//            Jwts.parserBuilder().setSigningKey(getSigningKey()).build().parseClaimsJws(token);
//            return true;
//        } catch (JwtException e) {
//            return false;
//        }
//    }
//}
