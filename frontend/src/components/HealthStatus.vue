<script setup lang="ts">
import { useQuery } from '@tanstack/vue-query'
import { fetchHealth } from '@/api/health'

// 백엔드 연결 확인용 (Vite 프록시 → /api/health). 기능 구현 후에는 지워도 된다.
const { data, isPending, isError } = useQuery({
  queryKey: ['health'],
  queryFn: fetchHealth,
  retry: false,
})
</script>

<template>
  <section class="rounded-lg border border-gray-200 p-4 text-sm" data-testid="health-status">
    <h2 class="mb-2 font-semibold text-gray-900">백엔드 연결 상태</h2>
    <p v-if="isPending" class="text-gray-500">확인 중…</p>
    <p v-else-if="isError" class="text-red-600">백엔드에 연결할 수 없어요 (bootRun 실행 여부 확인)</p>
    <dl v-else-if="data" class="grid grid-cols-[auto_1fr] gap-x-4 gap-y-1">
      <dt class="text-gray-500">전체</dt>
      <dd :class="data.status === 'UP' ? 'text-green-600' : 'text-red-600'">{{ data.status }}</dd>
      <dt class="text-gray-500">PostgreSQL</dt>
      <dd :class="data.db === 'UP' ? 'text-green-600' : 'text-red-600'">{{ data.db }}</dd>
      <dt class="text-gray-500">Redis</dt>
      <dd :class="data.redis === 'UP' ? 'text-green-600' : 'text-red-600'">{{ data.redis }}</dd>
    </dl>
  </section>
</template>
