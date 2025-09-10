package com.goodlog.backend.user.repository;

import com.goodlog.backend.user.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 👤 사용자 데이터 접근 계층
 * 
 * User 엔티티에 대한 데이터베이스 접근 메서드 정의
 * - 기본 CRUD 작업
 * - 이메일 기반 조회
 * - 소셜 로그인 사용자 조회
 */
@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    
    /**
     * 이메일로 사용자 조회
     */
    Optional<User> findByEmail(String email);
    
    /**
     * 이메일 존재 여부 확인
     */
    boolean existsByEmail(String email);
    
    /**
     * 소셜 로그인 제공자와 ID로 사용자 조회
     */
    Optional<User> findByProviderAndProviderId(User.Provider provider, String providerId);
    
    /**
     * 활성화된 사용자만 이메일로 조회
     */
    @Query("SELECT u FROM User u WHERE u.email = :email AND u.enabled = true")
    Optional<User> findByEmailAndEnabled(@Param("email") String email);
    
    /**
     * 제공자별 사용자 수 조회
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.provider = :provider")
    long countByProvider(@Param("provider") User.Provider provider);
    
    /**
     * 활성화된 사용자 수 조회
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.enabled = true")
    long countEnabledUsers();
}
