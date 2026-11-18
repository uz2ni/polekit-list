import axios, { AxiosError } from 'axios'
import type { ApiFailure } from '@/types/api'

/**
 * 공통 axios 인스턴스.
 * - baseURL '/api': 프론트와 API가 같은 출처(경로 분리). 로컬은 Vite 프록시가 백엔드로 넘긴다.
 * - withCredentials: 리프레시 토큰 HttpOnly 쿠키(Path=/api/auth)를 재발급 요청에 싣기 위해.
 */
export const api = axios.create({
  baseURL: '/api',
  withCredentials: true,
  timeout: 10_000,
})

// ---------------------------------------------------------------------------
// 요청 인터셉터: 액세스 토큰 첨부
// ---------------------------------------------------------------------------
// TODO(인증 작업): auth 스토어(메모리)의 액세스 토큰을 Authorization: Bearer 헤더로 붙인다.
//   액세스 토큰은 localStorage에 두지 않는다 (XSS 대비, docs/01-requirements.md 4.8).
api.interceptors.request.use((config) => config)

// ---------------------------------------------------------------------------
// 응답 인터셉터: 토큰 재발급 자리
// ---------------------------------------------------------------------------
// TODO(인증 작업): 401 + error.code === 'TOKEN_EXPIRED' 일 때만 재발급한다. TOKEN_INVALID는 재발급하지 않는다.
//
// ⚠️ 동시 요청 재발급 문제 (CLAUDE.md "구현 시 주의할 것")
//   통계 화면처럼 API 여러 개를 동시에 호출하다 토큰이 만료되면, 각 요청이 동시에 재발급을 시도한다.
//   리프레시 토큰 로테이션 때문에 두 번째 요청부터는 "이미 쓴 토큰 재사용"으로 감지돼 강제 로그아웃된다.
//   → 재발급 요청은 1개만 보내고(진행 중 Promise 공유), 나머지 실패 요청은 대기열에 넣었다가
//     새 토큰으로 재시도한다. 서버 쪽 유예 시간(직전 폐기 토큰 ~10초 허용)과 함께 구현한다.
//   → 재발급 자체가 실패(REFRESH_TOKEN_INVALID)하면 대기열을 모두 거절하고 로그인 화면으로 보낸다.
api.interceptors.response.use(
  (response) => response,
  (error: AxiosError<ApiFailure>) => Promise.reject(error),
)

/** axios 에러에서 공통 에러 본문을 꺼낸다 (서버가 공통 형식으로 응답하지 않았으면 undefined) */
export function getApiError(error: unknown) {
  if (axios.isAxiosError<ApiFailure>(error)) {
    return error.response?.data?.error
  }
  return undefined
}
