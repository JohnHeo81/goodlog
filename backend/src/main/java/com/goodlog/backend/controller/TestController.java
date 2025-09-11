package com.goodlog.backend.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 🌊 GoodLog Test Controller (최소 구성)
 * 
 * Docker 환경 테스트용 기본 API 엔드포인트
 * 실제 개발 시에는 도메인별 Controller로 분리 예정
 */
@RestController
@RequestMapping("/api")
public class TestController {
    
    private static final Logger logger = LoggerFactory.getLogger(TestController.class);

    /**
     * 기본 상태 확인 API
     * GET /api/status
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getStatus(HttpServletRequest request) {
        logger.info("🌊 Status API 호출됨 - IP: {}, User-Agent: {}", 
                   request.getRemoteAddr(), request.getHeader("User-Agent"));
                   
        Map<String, Object> response = new HashMap<>();
        response.put("service", "goodlog-backend");
        response.put("status", "running");
        response.put("timestamp", LocalDateTime.now());
        response.put("message", "🌊 GoodLog Backend is running successfully!");
        response.put("requestPath", request.getRequestURI());
        response.put("requestMethod", request.getMethod());
        
        logger.info("✅ Status API 응답 전송: {}", response);
        return ResponseEntity.ok(response);
    }
    
    /**
     * 간단한 Hello API  
     * GET /api/hello
     */
    @GetMapping("/hello")
    public ResponseEntity<Map<String, String>> hello(HttpServletRequest request) {
        logger.info("👋 Hello API 호출됨 - {}", request.getRequestURI());
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Hello from GoodLog Backend!");
        response.put("version", "1.0.0");
        response.put("environment", "docker");
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 루트 경로 API
     * GET /api/
     */
    @GetMapping("/")
    public ResponseEntity<String> root(HttpServletRequest request) {
        logger.info("🏠 Root API 호출됨 - {}", request.getRequestURI());
        return ResponseEntity.ok("🌊 GoodLog Backend API is working!");
    }
}
