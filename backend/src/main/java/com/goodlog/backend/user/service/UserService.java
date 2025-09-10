package com.goodlog.backend.user.service;

import com.goodlog.backend.common.BaseResponseStatus;
import com.goodlog.backend.user.model.EmailVerify;
import com.goodlog.backend.user.model.User;
import com.goodlog.backend.user.model.UserDto;
import com.goodlog.backend.user.repository.EmailVerifyRepository;
import com.goodlog.backend.user.repository.UserRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * 👤 사용자 서비스 계층
 * 
 * 사용자 관련 비즈니스 로직 처리
 * - 회원가입 및 이메일 인증
 * - 로그인 및 인증 처리
 * - 프로필 관리
 * - Spring Security UserDetailsService 구현
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService implements UserDetailsService {
    
    private final UserRepository userRepository;
    private final EmailVerifyRepository emailVerifyRepository;
    private final JavaMailSender emailSender;
    private final PasswordEncoder passwordEncoder;
    
    @Value("${app.domain:http://localhost:8080}")
    private String appDomain;
    
    /**
     * 회원가입 처리
     * 
     * @param dto 회원가입 정보
     * @throws RuntimeException 이메일 중복 시
     * @throws MessagingException 이메일 전송 실패 시
     */
    @Transactional
    public void signup(UserDto.Register dto) throws MessagingException {
        // 이메일 중복 체크
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException(BaseResponseStatus.DUPLICATE_USER_EMAIL.getMessage());
        }
        
        // 비밀번호 암호화
        String encodedPassword = passwordEncoder.encode(dto.getPassword());
        
        // 사용자 생성
        User user = User.builder()
                .email(dto.getEmail())
                .name(dto.getName())
                .password(encodedPassword)
                .provider(User.Provider.LOCAL)
                .enabled(false)
                .build();
        
        User savedUser = userRepository.save(user);
        
        // 이메일 인증 토큰 생성 및 전송
        sendEmailVerification(savedUser);
        
        log.info("회원가입 완료: {}", dto.getEmail());
    }
    
    /**
     * 이메일 인증 처리
     * 
     * @param uuid 인증 토큰
     * @throws RuntimeException 인증 실패 시
     */
    @Transactional
    public void verifyEmail(String uuid) {
        EmailVerify emailVerify = emailVerifyRepository.findByUuidAndNotExpired(uuid, LocalDateTime.now())
                .orElseThrow(() -> new RuntimeException(BaseResponseStatus.INVALID_EMAIL_RESET_TIMEOUT.getMessage()));
        
        User user = emailVerify.getUser();
        user.enableUser();
        userRepository.save(user);
        
        // 사용된 인증 토큰들 정리
        emailVerifyRepository.deleteByUser(user);
        
        log.info("이메일 인증 완료: {}", user.getEmail());
    }
    
    /**
     * 사용자 프로필 조회
     * 
     * @param userIdx 사용자 ID
     * @return 사용자 프로필 정보
     */
    public UserDto.UserProfile getUserProfile(Integer userIdx) {
        User user = userRepository.findById(userIdx)
                .orElseThrow(() -> new RuntimeException(BaseResponseStatus.USER_NOT_FOUND.getMessage()));
        
        return UserDto.UserProfile.from(user);
    }
    
    /**
     * 사용자 프로필 업데이트
     * 
     * @param authUser 인증된 사용자
     * @param dto 업데이트 정보
     * @return 업데이트된 프로필 정보
     */
    @Transactional
    public UserDto.UserProfile updateProfile(UserDto.AuthUser authUser, UserDto.UpdateProfile dto) {
        User user = userRepository.findById(authUser.getIdx())
                .orElseThrow(() -> new RuntimeException(BaseResponseStatus.USER_NOT_FOUND.getMessage()));
        
        user.updateProfile(dto.getName(), dto.getProfileImageUrl());
        User updatedUser = userRepository.save(user);
        
        log.info("프로필 업데이트 완료: {}", user.getEmail());
        return UserDto.UserProfile.from(updatedUser);
    }
    
    /**
     * 소셜 로그인 사용자 처리
     * 
     * @param email 이메일
     * @param name 이름
     * @param provider 제공자
     * @param providerId 제공자 ID
     * @param profileImageUrl 프로필 이미지
     * @return 사용자 정보
     */
    @Transactional
    public User processOAuth2User(String email, String name, User.Provider provider, 
                                 String providerId, String profileImageUrl) {
        // 기존 사용자 조회 (이메일 또는 제공자 ID)
        Optional<User> existingUser = userRepository.findByEmail(email);
        
        if (existingUser.isPresent()) {
            // 기존 사용자 정보 업데이트
            User user = existingUser.get();
            user.updateSocialInfo(name, profileImageUrl);
            return userRepository.save(user);
        } else {
            // 새 사용자 생성
            User newUser = User.builder()
                    .email(email)
                    .name(name)
                    .provider(provider)
                    .providerId(providerId)
                    .profileImageUrl(profileImageUrl)
                    .enabled(true) // 소셜 로그인은 즉시 활성화
                    .build();
            
            User savedUser = userRepository.save(newUser);
            log.info("소셜 로그인 신규 사용자 생성: {} ({})", email, provider);
            return savedUser;
        }
    }
    
    /**
     * Spring Security UserDetailsService 구현
     * 
     * @param username 사용자명 (이메일)
     * @return UserDetails 구현체
     * @throws UsernameNotFoundException 사용자를 찾을 수 없을 때
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByEmailAndEnabled(username)
                .orElseThrow(() -> new UsernameNotFoundException("사용자를 찾을 수 없습니다: " + username));
        
        return UserDto.AuthUser.from(user);
    }
    
    /**
     * 이메일 인증 메일 전송
     * 
     * @param user 사용자 정보
     * @throws MessagingException 메일 전송 실패 시
     */
    private void sendEmailVerification(User user) throws MessagingException {
        String uuid = UUID.randomUUID().toString();
        
        // 인증 토큰 저장
        EmailVerify emailVerify = EmailVerify.builder()
                .uuid(uuid)
                .user(user)
                .build();
        emailVerifyRepository.save(emailVerify);
        
        // 이메일 전송
        MimeMessage message = emailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        
        helper.setTo(user.getEmail());
        helper.setSubject("[🌊 DiveLog] 이메일 인증을 완료해주세요");
        
        String htmlContent = buildEmailVerificationContent(user.getName(), uuid);
        helper.setText(htmlContent, true);
        
        emailSender.send(message);
        log.info("이메일 인증 메일 전송: {}", user.getEmail());
    }
    
    /**
     * 이메일 인증 HTML 콘텐츠 생성
     */
    private String buildEmailVerificationContent(String userName, String uuid) {
        String verificationUrl = appDomain + "/api/user/verify?uuid=" + uuid;
        
        return """
            <div style="max-width: 600px; margin: 0 auto; font-family: Arial, sans-serif; line-height: 1.6;">
                <div style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); padding: 30px; text-align: center; border-radius: 10px 10px 0 0;">
                    <h1 style="color: white; margin: 0; font-size: 28px;">🌊 DiveLog</h1>
                    <p style="color: #f0f8ff; margin: 10px 0 0 0; font-size: 16px;">전세계 다이버들과 함께하는 로그북 플랫폼</p>
                </div>
                
                <div style="background: #ffffff; padding: 40px; border-radius: 0 0 10px 10px; box-shadow: 0 4px 15px rgba(0,0,0,0.1);">
                    <h2 style="color: #333; margin-top: 0;">안녕하세요, %s님! 👋</h2>
                    
                    <p style="color: #666; font-size: 16px; margin: 20px 0;">
                        DiveLog에 가입해주셔서 감사합니다!<br>
                        아래 버튼을 클릭하여 이메일 인증을 완료해주세요.
                    </p>
                    
                    <div style="text-align: center; margin: 30px 0;">
                        <a href="%s" 
                           style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); 
                                  color: white; 
                                  padding: 15px 30px; 
                                  text-decoration: none; 
                                  border-radius: 25px; 
                                  font-weight: bold; 
                                  font-size: 16px;
                                  display: inline-block;
                                  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);">
                            ✅ 이메일 인증하기
                        </a>
                    </div>
                    
                    <div style="background: #f8f9ff; padding: 20px; border-radius: 8px; margin: 30px 0;">
                        <p style="margin: 0; color: #666; font-size: 14px;">
                            💡 <strong>DiveLog로 할 수 있는 것들:</strong><br>
                            • 📸 OCR로 종이 로그북을 5분만에 디지털화<br>
                            • 🗺️ 3D 지도에서 다이빙 포인트 시각화<br>
                            • 🤝 전세계 다이버들과 경험 공유<br>
                            • 📊 개인 다이빙 통계 및 분석
                        </p>
                    </div>
                    
                    <p style="color: #999; font-size: 14px; margin: 30px 0 0 0; text-align: center;">
                        이 링크는 24시간 후에 만료됩니다.<br>
                        만약 이 이메일을 요청하지 않으셨다면, 무시하셔도 됩니다.
                    </p>
                </div>
                
                <div style="text-align: center; padding: 20px; color: #999; font-size: 12px;">
                    © 2024 DiveLog Team. Made with ❤️ for divers worldwide.
                </div>
            </div>
            """.formatted(userName, verificationUrl);
    }
    
    /**
     * 만료된 이메일 인증 토큰 정리 (스케줄러에서 호출)
     */
    @Transactional
    public void cleanupExpiredTokens() {
        emailVerifyRepository.deleteExpiredTokens(LocalDateTime.now());
        log.info("만료된 이메일 인증 토큰 정리 완료");
    }
}
