package com.yujamong.polekitlist.global.security;

import com.yujamong.polekitlist.global.common.ErrorResponse;
import com.yujamong.polekitlist.global.error.ErrorCode;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/**
 * Security 필터 단계의 실패는 @RestControllerAdvice까지 오지 않으므로,
 * 여기서 직접 공통 에러 응답(JSON)을 써준다.
 */
@Component
@RequiredArgsConstructor
public class SecurityErrorResponder {

    private final JsonMapper jsonMapper;

    public void write(HttpServletResponse response, ErrorCode code) throws IOException {
        response.setStatus(code.getStatus().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        jsonMapper.writeValue(response.getOutputStream(), ErrorResponse.of(code));
    }
}
