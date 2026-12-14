package com.yujamong.polekitlist.global.error;

import lombok.Getter;

/**
 * 도메인 규칙 위반을 나타내는 예외. 서비스 코드에서 {@code throw new BusinessException(ErrorCode.CARD_NOT_FOUND)}처럼 쓴다.
 * 전역 예외 처리기가 {@link ErrorCode}의 HTTP 상태와 메시지로 공통 에러 응답을 만든다.
 */
@Getter
public class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    /** 기본 메시지 대신 상황에 맞는 메시지를 내려줄 때 */
    public BusinessException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
}
