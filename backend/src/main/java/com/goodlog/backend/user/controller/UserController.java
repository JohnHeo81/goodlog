package com.goodlog.backend.user.controller;

import com.goodlog.backend.common.BaseResponse;
import com.goodlog.backend.common.BaseResponseStatus;
import com.goodlog.backend.user.model.UserDto;
import com.goodlog.backend.user.service.UserService;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * 👤 사용자 컨트롤러
 * 
 * 사용자 관련 API 엔드포인트 제공
 * - 회원가입 및 이메일 인증
 * - 프로필 조회 및 수정
 * - 사용자 정보 관리
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/user")
public class UserController {
    
    private final UserService userService;
    
    /**
     * 회원가입
     * 
     * @param dto 회원가입 정보
     * @return 성공 응답
     */
    @PostMapping("/signup")
    public ResponseEntity<BaseResponse<String>> signup(@RequestBody UserDto.Register dto) {
        try {
            userService.signup(dto);
            
            return ResponseEntity.ok(BaseResponse.success(
                "회원가입이 완료되었습니다. 이메일을 확인하여 인증을 완료해주세요."
            ));
            
        } catch (MessagingException e) {
            log.error("이메일 전송 실패: {}", e.getMessage());
            return ResponseEntity.status(500)
                    .body(BaseResponse.error(BaseResponseStatus.EXTERNAL_API_ERROR));
            
        } catch (RuntimeException e) {
            log.error("회원가입 실패: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(BaseResponse.error(BaseResponseStatus.REQUEST_ERROR, e.getMessage()));
        }
    }
    
    /**
     * 이메일 인증
     * 
     * @param uuid 인증 토큰
     * @return 성공 응답
     */
    @GetMapping("/verify")
    public ResponseEntity<BaseResponse<String>> verifyEmail(@RequestParam String uuid) {
        try {
            userService.verifyEmail(uuid);
            
            return ResponseEntity.ok(BaseResponse.success(
                "이메일 인증이 완료되었습니다. 로그인하여 DiveLog를 시작해보세요!"
            ));
            
        } catch (RuntimeException e) {
            log.error("이메일 인증 실패: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(BaseResponse.error(BaseResponseStatus.INVALID_EMAIL_RESET_TIMEOUT));
        }
    }
    
    /**
     * 내 프로필 조회
     * 
     * @param authUser 인증된 사용자
     * @return 사용자 프로필 정보
     */
    @GetMapping("/profile")
    public ResponseEntity<BaseResponse<UserDto.UserProfile>> getMyProfile(
            @AuthenticationPrincipal UserDto.AuthUser authUser) {
        
        if (authUser == null) {
            return ResponseEntity.status(401)
                    .body(BaseResponse.error(BaseResponseStatus.INVALID_JWT));
        }
        
        try {
            UserDto.UserProfile profile = userService.getUserProfile(authUser.getIdx());
            
            return ResponseEntity.ok(BaseResponse.success(profile));
            
        } catch (RuntimeException e) {
            log.error("프로필 조회 실패: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(BaseResponse.error(BaseResponseStatus.USER_NOT_FOUND));
        }
    }
    
    /**
     * 다른 사용자 프로필 조회
     * 
     * @param userIdx 조회할 사용자 ID
     * @return 사용자 프로필 정보
     */
    @GetMapping("/profile/{userIdx}")
    public ResponseEntity<BaseResponse<UserDto.UserProfile>> getUserProfile(
            @PathVariable Integer userIdx) {
        
        try {
            UserDto.UserProfile profile = userService.getUserProfile(userIdx);
            
            return ResponseEntity.ok(BaseResponse.success(profile));
            
        } catch (RuntimeException e) {
            log.error("사용자 프로필 조회 실패: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(BaseResponse.error(BaseResponseStatus.USER_NOT_FOUND));
        }
    }
    
    /**
     * 프로필 수정
     * 
     * @param authUser 인증된 사용자
     * @param dto 수정할 프로필 정보
     * @return 수정된 프로필 정보
     */
    @PutMapping("/profile")
    public ResponseEntity<BaseResponse<UserDto.UserProfile>> updateProfile(
            @AuthenticationPrincipal UserDto.AuthUser authUser,
            @RequestBody UserDto.UpdateProfile dto) {
        
        if (authUser == null) {
            return ResponseEntity.status(401)
                    .body(BaseResponse.error(BaseResponseStatus.INVALID_JWT));
        }
        
        try {
            UserDto.UserProfile updatedProfile = userService.updateProfile(authUser, dto);
            
            return ResponseEntity.ok(BaseResponse.success(updatedProfile));
            
        } catch (RuntimeException e) {
            log.error("프로필 수정 실패: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(BaseResponse.error(BaseResponseStatus.REQUEST_ERROR, e.getMessage()));
        }
    }
    
    /**
     * 계정 탈퇴 (추후 구현)
     */
    @DeleteMapping("/account")
    public ResponseEntity<BaseResponse<String>> deleteAccount(
            @AuthenticationPrincipal UserDto.AuthUser authUser) {
        
        // TODO: 계정 탈퇴 로직 구현
        // - 다이빙 로그 데이터 처리 방안 결정 필요
        // - GDPR 준수를 위한 데이터 완전 삭제 또는 익명화
        
        return ResponseEntity.ok(BaseResponse.success("계정 탈퇴 기능은 준비 중입니다."));
    }
    
    /**
     * 이메일 재인증 요청 (추후 구현)
     */
    @PostMapping("/resend-verification")
    public ResponseEntity<BaseResponse<String>> resendVerificationEmail(
            @RequestParam String email) {
        
        // TODO: 이메일 재인증 로직 구현
        // - 이미 인증된 사용자 체크
        // - 요청 제한 (1분에 1회 등)
        
        return ResponseEntity.ok(BaseResponse.success("이메일 재인증 기능은 준비 중입니다."));
    }
}
