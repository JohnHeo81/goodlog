package com.goodlog.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * 🌊 GoodLog Security 설정 (최소 구성)
 * 
 * 개발환경 테스트용 - 모든 요청 허용
 * 실제 개발 시에는 JWT, OAuth2 등 추가 예정
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Security Filter Chain 설정
     * 현재: 모든 요청 허용 (개발환경 테스트용)
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // CSRF 비활성화 (REST API용)
            .csrf(csrf -> csrf.disable())
            
            // CORS 기본 허용
            .cors(cors -> cors.disable())
            
            // 모든 요청 허용 (테스트용)
            .authorizeHttpRequests(auth -> auth
                .anyRequest().permitAll()
            )
            
            // 폼 로그인 비활성화
            .formLogin(form -> form.disable())
            
            // HTTP Basic 비활성화  
            .httpBasic(basic -> basic.disable());
            
        return http.build();
    }
}
