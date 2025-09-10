package com.goodlog.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 🗄️ 데이터베이스 및 기본 설정
 * 
 * 데이터베이스 관련 Bean 및 기본 설정 관리
 * - PasswordEncoder 설정
 * - 기타 공통 Bean 설정
 */
@Configuration
public class DatabaseConfig {
    
    /**
     * 비밀번호 암호화 Bean
     * BCrypt 알고리즘 사용
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
