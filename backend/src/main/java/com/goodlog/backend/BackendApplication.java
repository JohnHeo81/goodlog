package com.goodlog.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * 🌊 GoodLog Backend Application
 * 
 * DiveLog 프로젝트의 메인 Spring Boot 애플리케이션
 * - 다이빙 로그북 디지털화 플랫폼
 * - OCR 기반 로그북 자동 변환
 * - 글로벌 다이빙 커뮤니티 플랫폼
 * 
 * @author goodlog-project team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableJpaAuditing
public class BackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);
    }

}
