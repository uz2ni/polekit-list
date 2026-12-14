---
paths:
  - "frontend/**"
---

# 프론트엔드 규칙

- **UI는 `docs/04-ui-design.md`(v3 확정)를 따른다.** 색·간격·컴포넌트·문구 톤은 그 문서의 토큰과 컴포넌트 정의를 쓴다. 시안: https://claude.ai/artifact/WvP5LUQ7WNiFafbwwpwdNQ (`v3 확정` 페이지).
- **API 호출은 `src/api/`에만** 둔다. 컴포넌트에서 axios를 직접 부르지 않는다. 서버 상태는 TanStack Query(`useQuery`, `useMutation`)로 다룬다.
- **응답 타입**은 `src/types/api.ts`의 `ApiResponse<T>`와 `ErrorCode`를 쓴다. 백엔드 DTO가 바뀌면 `npm run gen:api`로 `openapi.d.ts`를 다시 만든다.
- **토큰 재발급**: `TOKEN_EXPIRED`일 때만 재발급하고, 재발급 요청은 1번만 보낸 뒤 나머지 요청은 대기열에서 새 토큰으로 재시도한다(CLAUDE.md "토큰 재발급 동시 요청 문제"). `TOKEN_INVALID`는 재발급하지 않는다.
- **액세스 토큰은 메모리(Pinia)에만** 둔다. `localStorage`·`sessionStorage`에 토큰을 넣지 않는다.
- **표시 매핑은 한 곳에서**: 결과·난이도·성장 단계의 라벨과 클래스는 `src/constants/display.ts`에서만 관리한다. 성장 단계는 순수 함수 `stageOf(bestResult)`로 계산한다.
- **Tailwind 클래스는 완성된 문자열로** 쓴다. `bg-${color}`처럼 조합하면 빌드에서 빠진다.
- **날짜 판정은 KST** 기준이다("오늘", 이번 주 월요일).
- 컴포넌트는 `<script setup lang="ts">`로 쓴다.
- 작업 후 `npm run lint && npm run build`가 통과해야 한다.
