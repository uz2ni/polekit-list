package com.yujamong.polekitlist.global.security;

import com.yujamong.polekitlist.global.error.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

/**
 * 인증이 필요한 API에 인증 없이 들어왔을 때 401.
 * <p>
 * 어떤 401 코드를 내려줄지는 요청 속성 {@link #ERROR_CODE_ATTRIBUTE}로 정한다.
 * 인증 작업에서 만들 JWT 필터가 토큰 만료면 TOKEN_EXPIRED, 위조·형식 오류면 TOKEN_INVALID를 이 속성에 담는다.
 * 프론트는 TOKEN_EXPIRED일 때만 재발급을 시도하므로, 토큰이 아예 없거나 판단할 수 없으면 TOKEN_INVALID로 둔다
 * (재발급을 시도하지 않는 쪽이 안전하다).
 */
@Component
@RequiredArgsConstructor
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    public static final String ERROR_CODE_ATTRIBUTE = RestAuthenticationEntryPoint.class.getName() + ".ERROR_CODE";

    private final SecurityErrorResponder responder;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        Object attr = request.getAttribute(ERROR_CODE_ATTRIBUTE);
        ErrorCode code = attr instanceof ErrorCode ec ? ec : ErrorCode.TOKEN_INVALID;
        responder.write(response, code);
    }
}
