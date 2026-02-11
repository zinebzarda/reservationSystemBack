package com.apexiom.core.security.config;

import com.apexiom.modules.user.entity.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
public class JwtService {

  // Utiliser une clé Base64 d'au moins 256 bits (32 octets)
  private static final String SECRET_KEY_BASE64 = "Z3Vuc3RlcmlhbGx5c2VjdXJlYmFzZTY0c2VjcmV0MTIzNDU2Nzg5MDEyMzQ1Ng==";

  private static final long EXPIRATION = 1000 * 60 * 60 * 24; // 24h

  private Key getSigningKey() {
    byte[] keyBytes = Decoders.BASE64.decode(SECRET_KEY_BASE64);
    return Keys.hmacShaKeyFor(keyBytes);
  }

  public String generateToken(User user) {
    Map<String, Object> claims = new HashMap<>();
    claims.put("role", "OWNER");
    return createToken(claims, user.getEmail());
  }

  public String generateRefreshToken(User user) {
    return createToken(new HashMap<>(), user.getEmail(), EXPIRATION * 7); // 7 jours
  }

  private String createToken(Map<String, Object> claims, String subject) {
    return createToken(claims, subject, EXPIRATION);
  }

  private String createToken(Map<String, Object> claims, String subject, long expiration) {
    return Jwts.builder()
            .setClaims(claims)
            .setSubject(subject)
            .setIssuedAt(new Date(System.currentTimeMillis()))
            .setExpiration(new Date(System.currentTimeMillis() + expiration))
            .signWith(getSigningKey(), SignatureAlgorithm.HS256)
            .compact();
  }

  public String extractUsername(String token) {
    return Jwts.parserBuilder()
            .setSigningKey(getSigningKey())
            .build()
            .parseClaimsJws(token)
            .getBody()
            .getSubject();
  }

  public boolean isTokenValid(String token, User user) {
    String username = extractUsername(token);
    return username.equals(user.getEmail()) && !isTokenExpired(token);
  }

  private boolean isTokenExpired(String token) {
    Date expiration = Jwts.parserBuilder()
            .setSigningKey(getSigningKey())
            .build()
            .parseClaimsJws(token)
            .getBody()
            .getExpiration();
    return expiration.before(new Date());
  }
}
