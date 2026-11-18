import { defineStore } from 'pinia'
import { computed, ref } from 'vue'

/**
 * 인증 상태 스토어 (자리만).
 * 액세스 토큰은 메모리(이 스토어)에만 둔다. 새로고침하면 사라지고, 앱 시작 시 재발급 API로 다시 받는다.
 *
 * TODO(인증 작업): login / logout / refresh 액션, 앱 시작 시 재발급, 라우터 가드 연동
 */
export const useAuthStore = defineStore('auth', () => {
  const accessToken = ref<string | null>(null)
  const isLoggedIn = computed(() => accessToken.value !== null)

  function setAccessToken(token: string | null) {
    accessToken.value = token
  }

  return { accessToken, isLoggedIn, setAccessToken }
})
