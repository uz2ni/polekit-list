package com.yujamong.polekitlist.global.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/**
 * 성공 응답 래퍼 (02-api-design.md 2장).
 * <pre>{"success": true, "data": ...}</pre>
 * 돌려줄 값이 없어도 204 대신 200 + {@code "data": null}로 응답한다. 그래서 data는 null이어도 항상 직렬화한다.
 * <p>
 * 실패 응답은 형태가 달라({@code error} 필드) {@link ErrorResponse}로 분리했다.
 * 한 클래스에 둘을 넣으면 성공 응답에 {@code "error": null}, 실패 응답에 {@code "data": null}이 섞여 나간다.
 */
@JsonPropertyOrder({"success", "data"})
public record ApiResponse<T>(
        boolean success,
        @JsonInclude(JsonInclude.Include.ALWAYS) T data
) {

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data);
    }

    public static ApiResponse<Void> ok() {
        return new ApiResponse<>(true, null);
    }
}
