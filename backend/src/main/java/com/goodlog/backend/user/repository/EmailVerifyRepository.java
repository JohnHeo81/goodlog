package com.goodlog.backend.user.repository;

import com.goodlog.backend.user.model.EmailVerify;
import com.goodlog.backend.user.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 📧 이메일 인증 데이터 접근 계층
 * 
 * EmailVerify 엔티티에 대한 데이터베이스 접근 메서드 정의
 * - UUID 기반 인증 토큰 관리
 * - 만료된 토큰 정리
 * - 사용자별 인증 기록 조회
 */
@Repository
public interface EmailVerifyRepository extends JpaRepository<EmailVerify, Integer> {
    
    /**
     * UUID로 이메일 인증 정보 조회
     */
    Optional<EmailVerify> findByUuid(String uuid);
    
    /**
     * 사용자의 모든 이메일 인증 기록 조회
     */
    List<EmailVerify> findByUserOrderByCreatedAtDesc(User user);
    
    /**
     * 만료되지 않은 UUID 조회
     */
    @Query("SELECT ev FROM EmailVerify ev WHERE ev.uuid = :uuid AND ev.expiresAt > :now")
    Optional<EmailVerify> findByUuidAndNotExpired(@Param("uuid") String uuid, @Param("now") LocalDateTime now);
    
    /**
     * 만료된 이메일 인증 토큰들 조회
     */
    @Query("SELECT ev FROM EmailVerify ev WHERE ev.expiresAt < :now")
    List<EmailVerify> findExpiredTokens(@Param("now") LocalDateTime now);
    
    /**
     * 사용자의 최근 이메일 인증 토큰 조회
     */
    @Query("SELECT ev FROM EmailVerify ev WHERE ev.user = :user ORDER BY ev.createdAt DESC LIMIT 1")
    Optional<EmailVerify> findLatestByUser(@Param("user") User user);
    
    /**
     * 만료된 토큰 삭제
     */
    @Query("DELETE FROM EmailVerify ev WHERE ev.expiresAt < :now")
    void deleteExpiredTokens(@Param("now") LocalDateTime now);
    
    /**
     * 사용자의 모든 인증 토큰 삭제
     */
    void deleteByUser(User user);
}
