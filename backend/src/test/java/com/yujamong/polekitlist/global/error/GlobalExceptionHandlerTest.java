package com.yujamong.polekitlist.global.error;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.yujamong.polekitlist.IntegrationTest;
import com.yujamong.polekitlist.global.common.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 공통 응답·에러 형식 테스트 (02-api-design.md 2장).
 * 테스트 전용 컨트롤러로 각 예외를 일으켜 응답 JSON 형태를 확인한다.
 */
@IntegrationTest
@AutoConfigureMockMvc
@Import(GlobalExceptionHandlerTest.TestController.class)
class GlobalExceptionHandlerTest {

    @Autowired
    MockMvc mvc;

    @Nested
    @DisplayName("인증된 요청")
    @WithMockUser
    class Authenticated {

        @Test
        @DisplayName("성공 응답: data가 null이어도 success/data 형태로 200")
        void successWithNullData() throws Exception {
            // jsonPath().exists()는 null 값을 "없음"으로 보므로, 본문 문자열로 "data": null 키 존재를 확인한다
            mvc.perform(get("/api/test/ok"))
                    .andExpect(status().isOk())
                    .andExpect(content().string("{\"success\":true,\"data\":null}"));
        }

        @Test
        @DisplayName("비즈니스 예외: ErrorCode의 상태·코드·메시지로 응답하고 fields는 없다")
        void businessException() throws Exception {
            mvc.perform(get("/api/test/business"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.code").value("CARD_NOT_FOUND"))
                    .andExpect(jsonPath("$.error.message").value(ErrorCode.CARD_NOT_FOUND.getMessage()))
                    .andExpect(jsonPath("$.error.fields").doesNotExist())
                    .andExpect(jsonPath("$.data").doesNotExist());
        }

        @Test
        @DisplayName("입력값 검증 실패: 400 VALIDATION_ERROR + 항목별 fields")
        void validationError() throws Exception {
            mvc.perform(post("/api/test/validation")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"name\": \"\", \"weeklyGoal\": 0}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"))
                    .andExpect(jsonPath("$.error.fields[*].field").value(containsInAnyOrder("name", "weeklyGoal")))
                    .andExpect(jsonPath("$.error.fields[0].reason").isNotEmpty());
        }

        @Test
        @DisplayName("JSON 형식 오류: 400 VALIDATION_ERROR")
        void malformedJson() throws Exception {
            mvc.perform(post("/api/test/validation")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{not json"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
        }

        @Test
        @DisplayName("예상치 못한 예외: 500 INTERNAL_ERROR, 내부 메시지는 노출하지 않는다")
        void unexpectedException() throws Exception {
            mvc.perform(get("/api/test/unexpected"))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.code").value("INTERNAL_ERROR"))
                    .andExpect(content().string(not(containsString("secret"))))
                    .andExpect(content().string(not(containsString("IllegalStateException"))));
        }

        @Test
        @DisplayName("없는 경로: 404 NOT_FOUND")
        void noHandler() throws Exception {
            mvc.perform(get("/api/no-such-path"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.error.code").value("NOT_FOUND"));
        }
    }

    @Nested
    @DisplayName("인증 없는 요청")
    class Anonymous {

        @Test
        @DisplayName("인증 필요한 API: 401 TOKEN_INVALID (공통 에러 형식)")
        void unauthorized() throws Exception {
            mvc.perform(get("/api/test/ok"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.code").value("TOKEN_INVALID"));
        }

        @Test
        @DisplayName("/api/health는 인증 없이 DB·Redis UP을 반환한다")
        void health() throws Exception {
            mvc.perform(get("/api/health"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.status").value("UP"))
                    .andExpect(jsonPath("$.data.db").value("UP"))
                    .andExpect(jsonPath("$.data.redis").value("UP"));
        }
    }

    @TestConfiguration
    @RestController
    static class TestController {

        record TestRequest(@NotBlank String name, @Min(1) int weeklyGoal) {
        }

        @GetMapping("/api/test/ok")
        ApiResponse<Void> ok() {
            return ApiResponse.ok();
        }

        @GetMapping("/api/test/business")
        ApiResponse<Void> business() {
            throw new BusinessException(ErrorCode.CARD_NOT_FOUND);
        }

        @PostMapping("/api/test/validation")
        ApiResponse<Void> validation(@Valid @RequestBody TestRequest request) {
            return ApiResponse.ok();
        }

        @GetMapping("/api/test/unexpected")
        ApiResponse<Void> unexpected() {
            throw new IllegalStateException("secret internal detail");
        }
    }
}
