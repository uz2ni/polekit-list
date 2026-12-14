package com.yujamong.polekitlist.global.security;

import jakarta.servlet.DispatcherType;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * 최소 Security 설정. JWT 필터 본체는 인증 작업에서 추가한다.
 * <ul>
 *   <li>세션 없음(STATELESS): 액세스 토큰을 매 요청 Authorization 헤더로 받는다.</li>
 *   <li>CSRF 비활성화: 액세스 토큰은 쿠키가 아닌 헤더로 오므로 CSRF 대상이 아니다.
 *       리프레시 토큰 쿠키는 SameSite=Strict + Path=/api/auth로 범위를 재발급 API로 좁힌다 (01-requirements.md 4.8).</li>
 *   <li>CORS 설정 없음: 프론트와 API가 같은 출처(경로 분리)라 필요 없다.</li>
 * </ul>
 */
@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    /** 인증 없이 열어두는 경로. 인증 작업에서 /api/auth/signup, login, refresh 등을 추가한다. */
    private static final String[] PUBLIC_PATHS = {
            "/api/health",
            // Swagger (springdoc 자체가 local 프로필에서만 켜지므로 다른 프로필에서는 404)
            "/api/docs/**",
            "/api/swagger-ui.html",
            "/api/swagger-ui/**",
    };

    private final RestAuthenticationEntryPoint authenticationEntryPoint;
    private final RestAccessDeniedHandler accessDeniedHandler;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .requestCache(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // 컨테이너의 /error 포워드가 다시 인증에 막혀 원래 에러가 401로 바뀌는 것을 막는다
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(PUBLIC_PATHS).permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler));
        return http.build();
    }
}
