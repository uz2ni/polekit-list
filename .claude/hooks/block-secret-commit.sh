#!/usr/bin/env bash
# Claude Code PreToolUse 훅 (Bash): git commit 직전에 스테이징된 파일 중 비밀 파일이 있으면 커밋을 막는다.
# 근거: .gitignore가 .env를 막지만 `git add -f`나 새 비밀 파일(키 등)은 막지 못한다. 유출되면 되돌릴 수 없으므로 시스템이 강제로 막는다.
# 종료 코드 2 = 도구 실행 차단(표준 오류 메시지가 Claude에게 전달됨), 0 = 통과.

input=$(cat)
command=$(printf '%s' "$input" | python3 -c 'import json,sys; print(json.load(sys.stdin).get("tool_input",{}).get("command",""))' 2>/dev/null)

# git commit 명령이 아니면 통과
if ! printf '%s' "$command" | grep -Eq '(^|[;&|[:space:]])git([[:space:]]+-C[[:space:]]+[^[:space:]]+)?[[:space:]]+commit([[:space:]]|$)'; then
  exit 0
fi

repo="${CLAUDE_PROJECT_DIR:-$(pwd)}"
staged=$(git -C "$repo" diff --cached --name-only 2>/dev/null)

# .env.example은 허용, 그 외 .env 계열·키·인증서 파일은 차단
blocked=$(printf '%s\n' "$staged" \
  | grep -E '(^|/)(\.env(\..+)?|.*\.(pem|key|p12|jks|keystore)|id_(rsa|ed25519|ecdsa)(\.pub)?)$' \
  | grep -Ev '(^|/)\.env\.example$')

if [ -n "$blocked" ]; then
  {
    echo "커밋 차단: 비밀 파일이 스테이징되어 있습니다."
    printf '%s\n' "$blocked" | sed 's/^/  - /'
    echo "git restore --staged <파일> 로 빼고, 필요하면 .gitignore에 추가하세요."
  } >&2
  exit 2
fi

exit 0
