<script setup lang="ts">
import { RouterLink, RouterView } from 'vue-router'

// 하단 탭: 기록장 / 통계 / 마이 (docs/01-requirements.md 8장)
const tabs = [
  { to: '/', label: '기록장', exact: true },
  { to: '/stats', label: '통계', exact: false },
  { to: '/my', label: '마이', exact: false },
] as const
</script>

<template>
  <div class="mx-auto flex min-h-dvh max-w-md flex-col bg-white">
    <main class="flex-1 px-4 pt-6 pb-20">
      <RouterView />
    </main>

    <nav
      class="fixed inset-x-0 bottom-0 mx-auto max-w-md border-t border-gray-200 bg-white"
      aria-label="하단 탭"
    >
      <ul class="grid grid-cols-3">
        <li v-for="tab in tabs" :key="tab.to">
          <RouterLink
            :to="tab.to"
            class="block py-3 text-center text-sm text-gray-500"
            :exact-active-class="tab.exact ? 'font-semibold text-gray-900' : ''"
            :active-class="tab.exact ? '' : 'font-semibold text-gray-900'"
          >
            {{ tab.label }}
          </RouterLink>
        </li>
      </ul>
    </nav>
  </div>
</template>
