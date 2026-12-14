# 폴킷리스트 Git 컨벤션

Dec 14, 2026

1인 개발이지만 브랜치와 PR로 작업 단위를 나눈다. 작업 단위가 히스토리에 그대로 남아, 무엇을 왜 만들었는지 PR 단위로 되짚을 수 있게 하기 위해서다.

## 1. 브랜치

```
main ──────────●─────────────────●──────────   배포된(배포할) 안정 버전
                \               /
develop ─────●───●───●───●───●─────●────────   다음 배포를 모으는 통합 브랜치
              \     /     \     /
feature/auth   ●───●       \   /
                feature/card ●
```

| 브랜치 | 역할 | 어디서 만들고, 어디로 합치나 |
| --- | --- | --- |
| `main` | 배포 가능한 안정 버전. 직접 커밋하지 않는다 | `develop`(또는 `hotfix/*`)에서 PR로만 합친다 |
| `develop` | 개발 통합 브랜치. 기능이 모이는 곳 | `feature/*`의 PR을 받는다. 작은 문서·설정 수정은 직접 커밋해도 된다 |
| `feature/{작업명}` | 기능·수정·문서 등 모든 작업 단위 | `develop`에서 만들고 `develop`으로 PR |
| `hotfix/{작업명}` | 배포 후 급한 수정 (필요할 때만) | `main`에서 만들고 `main`과 `develop` 양쪽에 합친다 |

**작업명 규칙**: 영어 소문자와 하이픈(kebab-case), 무엇을 하는지 드러나게 짧게.

- 좋은 예: `feature/auth`, `feature/card-crud`, `feature/tech-name-autocomplete`, `feature/stats-summary`, `hotfix/refresh-grace-period`
- 피할 것: `feature/test`, `feature/fix`, `feature/work1`

작업 단위는 CLAUDE.md의 순서(회원·인증 → 카드 → 기록 → 통계)를 따르고, 한 브랜치가 너무 커지면 나눈다(예: `feature/auth-signup-login`, `feature/auth-refresh`).

## 2. 합치는 방법

- `feature/*` → `develop`: **PR + Merge commit**(`--no-ff`). 브랜치 안의 커밋을 그대로 남긴다. 커밋마다 설계 근거를 적고 있어서 squash로 뭉개지 않는다. 기능 작업(코드)은 PR로 합쳐 작업 단위 기록을 남긴다.
- `develop` 직접 커밋: 문서 오타, 설정 한두 줄처럼 PR로 남길 만한 맥락이 없는 작은 수정만 허용한다.
- `develop` → `main`: **PR + Merge commit**. 배포 단위가 머지 커밋 하나로 보인다.
- PR 전에 `develop` 최신 내용을 받아(rebase 또는 merge) 충돌을 미리 해결한다.
- 합친 `feature/*` 브랜치는 삭제한다.

## 3. 브랜치 보호 규칙 (GitHub Rulesets)

1인 개발이라 리뷰 승인은 요구하지 않고, 실수로 컨벤션을 어기는 것만 막는다.

| 브랜치 | 규칙 | 근거 |
| --- | --- | --- |
| `main` | PR로만 합칠 수 있음(승인 0명), 강제 푸시 금지, 삭제 금지 | 배포 기준 브랜치라 검증되지 않은 커밋이 바로 들어가지 않게 한다 |
| `develop` | 강제 푸시 금지, 삭제 금지 (직접 푸시는 허용) | 1인 개발에서 작은 수정까지 PR을 강제하면 번거롭다. 대신 이력을 덮어쓰는 것만 막는다 |

PR마다 테스트를 자동으로 돌리는 CI(GitHub Actions)를 붙이면, `main` 규칙에 "CI 통과 필수"를 추가한다.

## 4. 커밋 메시지

[Conventional Commits](https://www.conventionalcommits.org/) 형식에 한국어 요약을 쓴다.

```
type(scope): 무엇을 했는지 한 줄 요약

- 무엇을 바꿨는지
- 왜 그렇게 했는지 (설계상 선택이면 근거를 꼭 남긴다)
```

| type | 쓰는 경우 |
| --- | --- |
| `feat` | 기능 추가 |
| `fix` | 버그 수정 |
| `refactor` | 동작 변화 없는 구조 개선 |
| `test` | 테스트만 추가·수정 |
| `docs` | 문서 |
| `chore` | 빌드·설정·의존성·이름 변경 등 |
| `perf` | 성능 개선 (측정 수치를 본문에 적는다) |

- `scope`는 선택이며 `backend`, `frontend`, 또는 도메인(`auth`, `card`, `record`, `stats`, `techname`)을 쓴다. 예: `feat(auth): 로그인·회원가입 API`
- 한 커밋에는 한 가지 일만 담는다. 이름 변경과 기능 추가를 섞지 않는다.
- 비밀값(`.env`, 키, 비밀번호)은 커밋하지 않는다.

## 5. PR

- 제목은 커밋 메시지 형식과 같다. 예: `feat(auth): 회원가입·로그인·토큰 재발급`
- 본문에 적을 것:
  - **무엇을**: 바꾼 내용 요약
  - **왜**: 설계상 선택과 근거, 설계 문서와 다르게 한 점(있다면 문서도 같이 고친다)
  - **테스트**: 추가한 테스트와 확인 방법
- `./gradlew test`, `npm run lint && npm run build`가 통과한 상태로 올린다.
