package com.yujamong.polekitlist.global.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.yujamong.polekitlist.global.error.ErrorCode;
import java.util.List;

/**
 * 실패 응답 (02-api-design.md 2장).
 * <pre>{"success": false, "error": {"code": "...", "message": "...", "fields": [...]}}</pre>
 * {@code fields}는 입력값 검증 실패(VALIDATION_ERROR)일 때만 담는다.
 */
@JsonPropertyOrder({"success", "error"})
public record ErrorResponse(boolean success, ErrorBody error) {

    public static ErrorResponse of(ErrorCode code) {
        return new ErrorResponse(false, new ErrorBody(code.name(), code.getMessage(), null));
    }

    public static ErrorResponse of(ErrorCode code, String message) {
        return new ErrorResponse(false, new ErrorBody(code.name(), message, null));
    }

    public static ErrorResponse ofFields(List<FieldErrorDetail> fields) {
        ErrorCode code = ErrorCode.VALIDATION_ERROR;
        return new ErrorResponse(false, new ErrorBody(code.name(), code.getMessage(), fields));
    }

    @JsonPropertyOrder({"code", "message", "fields"})
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ErrorBody(String code, String message, List<FieldErrorDetail> fields) {
    }

    /** 항목별 검증 실패 사유 */
    public record FieldErrorDetail(String field, String reason) {
    }
}
