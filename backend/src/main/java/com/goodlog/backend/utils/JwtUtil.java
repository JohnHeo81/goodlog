package com.goodlog.backend.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 🔐 JWT 토큰 유틸리티
 * 
 * JWT 토큰 생성, 검증, 파싱 기능 제공
 * - 액세스 토큰 관리
 * - 토큰 만료 시간 설정
 * - 클레임 추출 및 검증
 */
@Slf4j
@Component
public class JwtUtil {
    
    @Value("${jwt.secret:goodlog-secret-key-for-jwt-token-generation-minimum-32-characters}")
    private String SECRET;
    
    @Value("${jwt.expiration:7200000}") // 2시간 (밀리초)
    private Long EXPIRATION;
    
    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(SECRET.getBytes());
    }
    
    /**
     * JWT 토큰 생성
     * 
     * @param email 사용자 이메일
     * @param userIdx 사용자 ID
     * @param provider 로그인 제공자
     * @return 생성된 JWT 토큰
     */
    public String generateToken(String email, Integer userIdx, String provider) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("idx", userIdx);
        claims.put("email", email);
        claims.put("provider", provider);
        claims.put("role", "USER");
        
        return createToken(claims, email);
    }
    
    /**
     * JWT 토큰 생성 (기본 제공자)
     * 
     * @param email 사용자 이메일
     * @param userIdx 사용자 ID
     * @return 생성된 JWT 토큰
     */
    public String generateToken(String email, Integer userIdx) {
        return generateToken(email, userIdx, "LOCAL");
    }
    
    /**
     * 실제 토큰 생성 로직
     */
    private String createToken(Map<String, Object> claims, String subject) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + EXPIRATION);
        
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }
    
    /**
     * 토큰에서 클레임 추출
     * 
     * @param token JWT 토큰
     * @return 클레임 정보
     */
    public Claims getClaims(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            log.error("JWT 토큰 파싱 실패: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * 클레임에서 특정 값 추출
     * 
     * @param claims 클레임 정보
     * @param key 추출할 키
     * @return 클레임 값
     */
    public String getValue(Claims claims, String key) {
        if (claims == null) {
            return null;
        }
        
        Object value = claims.get(key);
        return value != null ? value.toString() : null;
    }
    
    /**
     * 토큰에서 사용자 이메일 추출
     * 
     * @param token JWT 토큰
     * @return 사용자 이메일
     */
    public String getEmailFromToken(String token) {
        Claims claims = getClaims(token);
        return getValue(claims, "email");
    }
    
    /**
     * 토큰에서 사용자 ID 추출
     * 
     * @param token JWT 토큰
     * @return 사용자 ID
     */
    public Integer getUserIdxFromToken(String token) {
        Claims claims = getClaims(token);
        String idx = getValue(claims, "idx");
        
        try {
            return idx != null ? Integer.parseInt(idx) : null;
        } catch (NumberFormatException e) {
            log.error("사용자 ID 파싱 실패: {}", idx);
            return null;
        }
    }
    
    /**
     * 토큰 유효성 검증
     * 
     * @param token JWT 토큰
     * @return 유효 여부
     */
    public boolean isTokenValid(String token) {
        try {
            Claims claims = getClaims(token);
            if (claims == null) {
                return false;
            }
            
            // 만료 시간 확인
            Date expiration = claims.getExpiration();
            return expiration.after(new Date());
            
        } catch (Exception e) {
            log.error("토큰 유효성 검증 실패: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * 토큰 만료 여부 확인
     * 
     * @param token JWT 토큰
     * @return 만료 여부
     */
    public boolean isTokenExpired(String token) {
        try {
            Claims claims = getClaims(token);
            if (claims == null) {
                return true;
            }
            
            Date expiration = claims.getExpiration();
            return expiration.before(new Date());
            
        } catch (Exception e) {
            log.error("토큰 만료 확인 실패: {}", e.getMessage());
            return true;
        }
    }
    
    /**
     * 토큰 남은 시간 (밀리초)
     * 
     * @param token JWT 토큰
     * @return 남은 시간 (밀리초)
     */
    public long getTimeToExpiration(String token) {
        try {
            Claims claims = getClaims(token);
            if (claims == null) {
                return 0;
            }
            
            Date expiration = claims.getExpiration();
            return Math.max(0, expiration.getTime() - new Date().getTime());
            
        } catch (Exception e) {
            log.error("토큰 만료 시간 계산 실패: {}", e.getMessage());
            return 0;
        }
    }
}
