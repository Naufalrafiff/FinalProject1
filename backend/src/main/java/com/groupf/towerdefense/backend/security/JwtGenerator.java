package com.groupf.towerdefense.backend.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Encoders;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.util.Date;
import java.util.concurrent.TimeUnit;

public class JwtGenerator {

  public static void main(String[] args) {
    // Define a secure, secret key (at least 256 bits for HS256)
    Key key = Keys.secretKeyFor(SignatureAlgorithm.HS256);
    String secretString = Encoders.BASE64.encode(key.getEncoded());

    // Set token expiration (e.g., 24 hours from now)
    Date now = new Date();
    Date expirationDate = new Date(now.getTime() + TimeUnit.HOURS.toMillis(24));

    // Generate the JWT token
    String token =
        Jwts.builder()
            .subject("user@example.com")
            .issuedAt(now)
            .expiration(expirationDate)
            .signWith(key)
            .compact();

    System.out.println("Generated JWT Token: " + token);
    System.out.println("Keep this secret key safe (Base64): " + secretString);
  }
}
