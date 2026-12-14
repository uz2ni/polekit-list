---
paths:
  - "frontend/**"
---

# 프론트엔드 규칙

이 파일은 다른 문서에 **없는** 프론트 코드 작성 규칙만 둔다. 원본은 아래 문서이며 여기서 반복하지 않는다.

- 화면·디자인 토큰·컴포넌트·문구 톤·성장 단계 표시·구현 주의점(`display.ts` 매핑, `stageOf`, Tailwind 클래스 조합 금지 등): `docs/04-ui-design.md` (특히 7장)
- 토큰 보관 위치와 재발급 대기열, `TOKEN_EXPIRED`/`TOKEN_INVALID` 구분, KST 날짜 판정: CLAUDE.md "핵심 결정"·"구현 시 주의할 것"
- API 형식: `docs/02-api-design.md`

## 코드 작성 규칙

- **API 호출은 `src/api/`에만** 둔다. 컴포넌트에서 axios를 직접 부르지 않는다. 서버 상태는 TanStack Query(`useQuery`, `useMutation`)로 다룬다.
- **응답 타입**은 `src/types/api.ts`의 `ApiResponse<T>`와 `ErrorCode`를 쓴다. 백엔드 DTO가 바뀌면 `npm run gen:api`로 `openapi.d.ts`를 다시 만든다.
- 컴포넌트는 `<script setup lang="ts">`로 쓴다.
- 작업 후 `npm run lint && npm run build`가 통과해야 한다.
