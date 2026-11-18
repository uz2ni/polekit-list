import { createRouter, createWebHistory } from 'vue-router'
import TabLayout from '@/components/layout/TabLayout.vue'

/**
 * 라우트 뼈대 (docs/01-requirements.md 8장 화면 목록).
 * 하단 탭(기록장 / 통계 / 마이)이 있는 화면은 TabLayout 아래에 둔다.
 *
 * TODO(인증 작업): meta.requiresAuth 가드 — 앱 시작 시 재발급 API 호출, 실패하면 /login 으로.
 */
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: () => import('@/pages/LoginPage.vue'),
    },
    {
      path: '/signup',
      name: 'signup',
      component: () => import('@/pages/SignupPage.vue'),
    },
    {
      path: '/',
      component: TabLayout,
      meta: { requiresAuth: true },
      children: [
        {
          path: '',
          name: 'records',
          component: () => import('@/pages/RecordsPage.vue'),
        },
        {
          path: 'cards/:id',
          name: 'card-detail',
          component: () => import('@/pages/CardDetailPage.vue'),
          props: true,
        },
        {
          path: 'stats',
          name: 'stats',
          component: () => import('@/pages/StatsPage.vue'),
        },
        {
          path: 'my',
          name: 'my',
          component: () => import('@/pages/MyPage.vue'),
        },
      ],
    },
    {
      path: '/:pathMatch(.*)*',
      redirect: '/',
    },
  ],
})

export default router
