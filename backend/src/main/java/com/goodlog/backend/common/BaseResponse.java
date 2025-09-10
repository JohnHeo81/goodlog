package com.goodlog.backend.common;

import lombok.Getter;
import lombok.Setter;

import static com.goodlog.backend.common.BaseResponseStatus.SUCCESS;

/**
 * 🔄 API 공통 응답 포맷
 * 
 * 모든 API 응답에 사용되는 표준 응답 형식
 * - 성공/실패 여부
 * - 응답 코드 및 메시지
 * - 실제 데이터 결과
 * 
 * @param <T> 응답 데이터 타입
 */
@Getter
@Setter
public class BaseResponse<T> {
    private boolean success;
    private int code;
    private String message;
    private T results;

    public BaseResponse(boolean success, int code, String message, T results) {
        this.success = success;
        this.code = code;
        this.message = message;
        this.results = results;
    }

    /**
     * 성공 응답 생성
     */
    public static <T> BaseResponse<T> success(T results) {
        return new BaseResponse<>(SUCCESS.isSuccess(), SUCCESS.getCode(), SUCCESS.getMessage(), results);
    }

    /**
     * 에러 응답 생성
     */
    public static <T> BaseResponse<T> error(BaseResponseStatus status) {
        return new BaseResponse<>(status.isSuccess(), status.getCode(), status.getMessage(), null);
    }

    /**
     * 에러 응답 생성 (데이터 포함)
     */
    public static <T> BaseResponse<T> error(BaseResponseStatus status, T results) {
        return new BaseResponse<>(status.isSuccess(), status.getCode(), status.getMessage(), results);
    }
}
