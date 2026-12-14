package com.yujamong.polekitlist.global.health;

import com.yujamong.polekitlist.global.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Health", description = "서버·인프라 연결 상태")
@RestController
@RequiredArgsConstructor
public class HealthController {

    private final HealthService healthService;

    @Operation(summary = "DB·Redis 연결 상태 조회", description = "인증 없이 호출할 수 있다.")
    @GetMapping("/api/health")
    public ApiResponse<HealthResponse> health() {
        return ApiResponse.ok(healthService.check());
    }
}
