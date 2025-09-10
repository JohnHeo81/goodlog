package com.goodlog.backend.config;

import com.goodlog.backend.common.BaseResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 🏥 헬스체크 컨트롤러
 * 
 * 서버 상태 확인 및 기본 정보 제공
 * - 서버 생존 여부 확인
 * - 버전 정보 제공
 * - 데이터베이스 연결 상태 확인 (추후 구현)
 */
@RestController
@RequestMapping("/api")
public class HealthController {
    
    /**
     * 기본 헬스체크
     */
    @GetMapping("/health")
    public ResponseEntity<BaseResponse<Map<String, Object>>> health() {
        Map<String, Object> healthInfo = new HashMap<>();
        healthInfo.put("status", "UP");
        healthInfo.put("timestamp", LocalDateTime.now());
        healthInfo.put("service", "GoodLog Backend");
        healthInfo.put("version", "1.0.0");
        healthInfo.put("message", "🌊 DiveLog 서버가 정상적으로 작동 중입니다!");
        
        return ResponseEntity.ok(BaseResponse.success(healthInfo));
    }
    
    /**
     * 상세 상태 정보
     */
    @GetMapping("/status")
    public ResponseEntity<BaseResponse<Map<String, Object>>> status() {
        Map<String, Object> status = new HashMap<>();
        
        // 기본 정보
        status.put("application", "GoodLog Backend");
        status.put("version", "1.0.0");
        status.put("profile", "local"); // TODO: 실제 프로필에서 가져오기
        status.put("timestamp", LocalDateTime.now());
        
        // 시스템 정보
        Map<String, Object> system = new HashMap<>();
        system.put("java.version", System.getProperty("java.version"));
        system.put("os.name", System.getProperty("os.name"));
        system.put("available.processors", Runtime.getRuntime().availableProcessors());
        system.put("max.memory", Runtime.getRuntime().maxMemory() / 1024 / 1024 + " MB");
        status.put("system", system);
        
        // 기능 상태 (추후 실제 체크 로직 구현)
        Map<String, String> features = new HashMap<>();
        features.put("database", "UP");
        features.put("redis", "UP");
        features.put("email", "UP");
        features.put("oauth2", "UP");
        features.put("s3", "UP");
        status.put("features", features);
        
        return ResponseEntity.ok(BaseResponse.success(status));
    }
    
    /**
     * 간단한 ping-pong 테스트
     */
    @GetMapping("/ping")
    public ResponseEntity<BaseResponse<String>> ping() {
        return ResponseEntity.ok(BaseResponse.success("pong! 🏓"));
    }
}
