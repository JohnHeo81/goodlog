package com.goodlog.backend.user.model;

import lombok.Builder;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 👤 사용자 DTO 클래스 모음
 * 
 * 사용자 관련 데이터 전송 객체들을 내부 static 클래스로 관리
 * - 로그인, 회원가입, 프로필 등 다양한 용도별 DTO
 * - Entity ↔ DTO 변환 메서드 포함
 * - Spring Security 연동을 위한 UserDetails, OAuth2User 구현
 */
public class UserDto {
    
    /**
     * 로그인 요청 DTO
     */
    @Getter
    public static class Login {
        private String email;
        private String password;
    }
    
    /**
     * 회원가입 요청 DTO
     */
    @Getter
    public static class Register {
        private String email;
        private String name;
        private String password;
        
        /**
         * DTO → Entity 변환
         */
        public User toEntity() {
            return User.builder()
                    .email(email)
                    .name(name)
                    .password(password)
                    .enabled(false)
                    .provider(User.Provider.LOCAL)
                    .build();
        }
    }
    
    /**
     * 프로필 업데이트 요청 DTO
     */
    @Getter
    public static class UpdateProfile {
        private String name;
        private String profileImageUrl;
    }
    
    /**
     * 로그인 응답 DTO
     */
    @Getter
    @Builder
    public static class LoginRes {
        private Integer idx;
        private String email;
        private String name;
        private String profileImageUrl;
        private User.Provider provider;
        
        /**
         * AuthUser → LoginRes 변환
         */
        public static LoginRes from(AuthUser authUser) {
            return LoginRes.builder()
                    .idx(authUser.getIdx())
                    .email(authUser.getEmail())
                    .name(authUser.getName())
                    .profileImageUrl(authUser.getProfileImageUrl())
                    .provider(authUser.getProvider())
                    .build();
        }
    }
    
    /**
     * 사용자 프로필 응답 DTO
     */
    @Getter
    @Builder
    public static class UserProfile {
        private Integer idx;
        private String email;
        private String name;
        private String profileImageUrl;
        private User.Provider provider;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        
        /**
         * Entity → UserProfile 변환
         */
        public static UserProfile from(User entity) {
            return UserProfile.builder()
                    .idx(entity.getIdx())
                    .email(entity.getEmail())
                    .name(entity.getName())
                    .profileImageUrl(entity.getProfileImageUrl())
                    .provider(entity.getProvider())
                    .createdAt(entity.getCreatedAt())
                    .updatedAt(entity.getUpdatedAt())
                    .build();
        }
    }
    
    /**
     * Spring Security 인증용 DTO
     * UserDetails, OAuth2User 인터페이스 구현
     */
    @Getter
    @Builder
    public static class AuthUser implements UserDetails, OAuth2User {
        private Integer idx;
        private String email;
        private String password;
        private String name;
        private String profileImageUrl;
        private User.Provider provider;
        private Boolean enabled;
        private Map<String, Object> attributes;
        
        /**
         * Entity → AuthUser 변환
         */
        public static AuthUser from(User entity) {
            return AuthUser.builder()
                    .idx(entity.getIdx())
                    .email(entity.getEmail())
                    .password(entity.getPassword())
                    .name(entity.getName())
                    .profileImageUrl(entity.getProfileImageUrl())
                    .provider(entity.getProvider())
                    .enabled(entity.getEnabled())
                    .build();
        }
        
        /**
         * 소셜 로그인용 AuthUser 생성
         */
        public static AuthUser fromOAuth2(User entity, Map<String, Object> attributes) {
            return AuthUser.builder()
                    .idx(entity.getIdx())
                    .email(entity.getEmail())
                    .name(entity.getName())
                    .profileImageUrl(entity.getProfileImageUrl())
                    .provider(entity.getProvider())
                    .enabled(entity.getEnabled())
                    .attributes(attributes)
                    .build();
        }
        
        // UserDetails 구현
        @Override
        public Collection<? extends GrantedAuthority> getAuthorities() {
            return List.of(new SimpleGrantedAuthority("ROLE_USER"));
        }
        
        @Override
        public String getUsername() {
            return email;
        }
        
        @Override
        public String getPassword() {
            // 소셜 로그인 사용자는 패스워드가 없을 수 있음
            return password != null ? "{noop}" + password : null;
        }
        
        @Override
        public boolean isAccountNonExpired() {
            return true;
        }
        
        @Override
        public boolean isAccountNonLocked() {
            return true;
        }
        
        @Override
        public boolean isCredentialsNonExpired() {
            return true;
        }
        
        @Override
        public boolean isEnabled() {
            return enabled != null && enabled;
        }
        
        // OAuth2User 구현
        @Override
        public Map<String, Object> getAttributes() {
            return attributes;
        }
        
        @Override
        public String getName() {
            return name;
        }
    }
}
