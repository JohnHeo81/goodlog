package com.goodlog.backend.common;

import lombok.Getter;

/**
 * 📋 API 응답 상태 코드 관리
 * 
 * 에러 코드와 메시지를 중앙에서 관리
 * 20000번대: 성공
 * 30000번대: 요청 오류, Validation 오류  
 * 40000번대: 응답 오류
 * 50000번대: 데이터베이스 오류
 * 60000번대: 서버 오류
 * 70000번대: 비즈니스 로직 오류
 */
@Getter
public enum BaseResponseStatus {
    /**
     * 20000 : 요청 성공
     */
    SUCCESS(true, 20000, "요청에 성공하였습니다."),

    /**
     * 30000 : Request 오류, Validation 오류
     */
    // Common
    REQUEST_ERROR(false, 30001, "입력값을 확인해주세요."),
    EXPIRED_JWT(false, 30002, "JWT 토큰이 만료되었습니다."),
    INVALID_JWT(false, 30003, "유효하지 않은 JWT입니다."),
    INVALID_USER_ROLE(false, 30004, "권한이 없는 유저의 접근입니다."),
    
    // Auth & User
    INVALID_USER_INFO(false, 30010, "이메일 또는 비밀번호를 확인해주세요."),
    INVALID_USER_DISABLED(false, 30011, "이메일 인증이 필요합니다. 이메일을 확인해주세요."),
    DUPLICATE_USER_EMAIL(false, 30012, "중복된 이메일입니다. 다른 이메일을 사용해주세요."),
    INVALID_USER_PASSWORD(false, 30013, "비밀번호가 일치하지 않습니다."),
    INVALID_USER_EMAIL(false, 30014, "이메일 정보가 잘못되었습니다."),
    INVALID_EMAIL_RESET_TIMEOUT(false, 30015, "이메일 변경 링크가 만료되었습니다. 다시 시도해주세요."),
    USER_NOT_FOUND(false, 30016, "사용자를 찾을 수 없습니다."),
    
    // Dive Log
    DIVE_LOG_NOT_FOUND(false, 30020, "다이빙 로그를 찾을 수 없습니다."),
    INVALID_DIVE_LOG_ACCESS(false, 30021, "해당 다이빙 로그에 접근할 권한이 없습니다."),
    DUPLICATE_DIVE_LOG_NUMBER(false, 30022, "이미 존재하는 로그 번호입니다."),
    INVALID_DIVE_DATE(false, 30023, "올바르지 않은 다이빙 날짜입니다."),
    INVALID_DIVE_DEPTH(false, 30024, "다이빙 수심이 올바르지 않습니다."),

    /**
     * 40000 : Response 오류
     */
    RESPONSE_ERROR(false, 40001, "값을 불러오는데 실패하였습니다."),
    RESPONSE_NULL_ERROR(false, 40002, "요청한 데이터가 존재하지 않습니다."),
    
    // File Upload
    FILE_UPLOAD_ERROR(false, 40010, "파일 업로드에 실패했습니다."),
    INVALID_FILE_FORMAT(false, 40011, "지원하지 않는 파일 형식입니다."),
    FILE_SIZE_EXCEEDED(false, 40012, "파일 크기가 제한을 초과했습니다."),
    
    // OCR
    OCR_PROCESSING_ERROR(false, 40020, "OCR 처리 중 오류가 발생했습니다."),
    OCR_INVALID_IMAGE(false, 40021, "OCR 처리에 적합하지 않은 이미지입니다."),

    /**
     * 50000 : Database 오류
     */
    DATABASE_ERROR(false, 50001, "데이터베이스 연결에 실패하였습니다."),
    DATABASE_CONSTRAINT_ERROR(false, 50002, "데이터베이스 제약조건 위반입니다."),

    /**
     * 60000 : Server 오류
     */
    SERVER_ERROR(false, 60001, "서버와의 연결에 실패하였습니다."),
    EXTERNAL_API_ERROR(false, 60002, "외부 API 호출에 실패했습니다."),

    /**
     * 70000 : 비즈니스 로직 오류
     */
    BUSINESS_LOGIC_ERROR(false, 70001, "비즈니스 로직 처리 중 오류가 발생했습니다."),
    COMMUNITY_ACCESS_DENIED(false, 70010, "커뮤니티 기능 접근이 제한되었습니다."),
    BUDDY_REQUEST_ERROR(false, 70011, "버디 요청 처리 중 오류가 발생했습니다.");

    private final boolean isSuccess;
    private final int code;
    private final String message;

    BaseResponseStatus(boolean isSuccess, int code, String message) {
        this.isSuccess = isSuccess;
        this.code = code;
        this.message = message;
    }
}
