package com.ra.project.security.jwt;

import com.ra.project.service.InvalidTokenService;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
@Slf4j
public class JWTProvider {

    @Value("${jwt_secret}")
    private String jwtSecret;

    @Value("${jwt_expire}")
    private int jwtExpire;

    @Value("${jwt_refresh}")
    private int jwtRefresh;

    @Autowired
    private InvalidTokenService invalidTokenService;

    private Key getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(String username){
        log.info("🔑 jwtSecret length: {}", jwtSecret.length());

        Date now = new Date();
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + jwtExpire))
                .signWith(getSigningKey(), SignatureAlgorithm.HS512)
                .compact();
    }

    public boolean validateToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            log.warn("⚠️ Token rỗng hoặc null, bỏ qua validate.");
            return false;
        }

        try {
            if (invalidTokenService.isInvalid(token)) {
                log.warn("Token bị thu hồi (blacklist)");
                throw new RuntimeException("Token không hợp lệ");
            }
            Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            log.error("JWT token error: {}", e.getMessage());
        }
        return false;
    }


    public String getEmailFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }
}
