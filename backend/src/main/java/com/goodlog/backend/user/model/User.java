package com.goodlog.backend.user.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 👤 사용자 엔티티
 * 
 * DiveLog 플랫폼의 사용자 정보를 관리
 * - 로컬 회원가입/로그인
 * - 소셜 로그인 (Google, Kakao)
 * - 이메일 인증 시스템
 * - 다이빙 로그와 연관관계
 */
@Getter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
@Table(name = "users")
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idx;
    
    @Column(nullable = false, unique = true, length = 255)
    private String email;
    
    @Column(nullable = false, length = 100)
    private String name;
    
    @Column(length = 255)
    private String password;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private Provider provider = Provider.LOCAL;
    
    @Column(name = "provider_id", length = 255)
    private String providerId;
    
    @Column(name = "profile_image_url", columnDefinition = "TEXT")
    private String profileImageUrl;
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean enabled = false;
    
    // JPA Auditing
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    // 연관관계
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EmailVerify> emailVerifyList;
    
    /**
     * 소셜 로그인 제공자 enum
     */
    public enum Provider {
        LOCAL, GOOGLE, KAKAO
    }
    
    /**
     * 이메일 인증 완료 처리
     */
    public void enableUser() {
        this.enabled = true;
    }
    
    /**
     * 소셜 로그인 사용자 정보 업데이트
     */
    public void updateSocialInfo(String name, String profileImageUrl) {
        if (name != null) {
            this.name = name;
        }
        if (profileImageUrl != null) {
            this.profileImageUrl = profileImageUrl;
        }
    }
    
    /**
     * 프로필 정보 업데이트
     */
    public void updateProfile(String name, String profileImageUrl) {
        if (name != null && !name.trim().isEmpty()) {
            this.name = name;
        }
        if (profileImageUrl != null) {
            this.profileImageUrl = profileImageUrl;
        }
    }
}
