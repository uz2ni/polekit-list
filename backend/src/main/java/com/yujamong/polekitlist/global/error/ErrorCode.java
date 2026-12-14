package com.yujamong.polekitlist.global.error;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * 에러 코드 전체 목록 (02-api-design.md 9장).
 * <p>
 * 응답의 {@code error.code}는 enum 이름 그대로 내려간다. 프론트는 이 문자열로 분기한다
 * (예: TOKEN_EXPIRED일 때만 재발급 시도).
 */
@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // 400
    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "입력값을 확인해주세요."),
    FUTURE_DATE(HttpStatus.BAD_REQUEST, "미래 날짜로는 기록할 수 없어요."),
    FORBIDDEN_WORD(HttpStatus.BAD_REQUEST, "사용할 수 없는 단어가 포함되어 있어요."),
    PASSWORD_MISMATCH(HttpStatus.BAD_REQUEST, "현재 비밀번호가 일치하지 않아요."),

    // 401
    LOGIN_FAILED(HttpStatus.UNAUTHORIZED, "이메일 또는 비밀번호가 일치하지 않아요."),
    TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "로그인이 만료되었어요."),
    TOKEN_INVALID(HttpStatus.UNAUTHORIZED, "유효하지 않은 인증 정보예요."),
    REFRESH_TOKEN_INVALID(HttpStatus.UNAUTHORIZED, "다시 로그인해주세요."),

    // 404 — 소유권 위반도 404로 응답해 존재 여부를 노출하지 않는다
    CARD_NOT_FOUND(HttpStatus.NOT_FOUND, "카드를 찾을 수 없어요."),
    RECORD_NOT_FOUND(HttpStatus.NOT_FOUND, "기록을 찾을 수 없어요."),

    // 409
    DUPLICATE_EMAIL(HttpStatus.CONFLICT, "이미 가입된 이메일이에요."),
    DUPLICATE_NICKNAME(HttpStatus.CONFLICT, "이미 사용 중인 닉네임이에요."),
    DUPLICATE_CARD(HttpStatus.CONFLICT, "이미 있는 카드예요."),

    // ---- 아래는 9장 표 밖의 공통 처리용 코드 (프레임워크 레벨 오류) ----
    // 9장은 도메인 에러 목록이라, 인가 실패·잘못된 요청 형식·서버 오류처럼
    // 어떤 API에서든 날 수 있는 경우를 위해 최소한으로 추가했다. (docs/02-api-design.md 9장에 함께 반영)
    ACCESS_DENIED(HttpStatus.FORBIDDEN, "접근 권한이 없어요."),
    NOT_FOUND(HttpStatus.NOT_FOUND, "요청한 경로를 찾을 수 없어요."),
    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "지원하지 않는 요청 방식이에요."),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "일시적인 오류가 발생했어요. 잠시 후 다시 시도해주세요.");

    private final HttpStatus status;
    private final String message;
}
