<script setup lang="ts">
// 기록장(카드 목록): 기술명 검색, 카드별 기술명·난이도·시도 횟수·최근 기록, "+ 기록", 새 카드 (TODO: 카드 작업)
import HealthStatus from '@/components/HealthStatus.vue'
</script>

<template>
  <section class="space-y-4">
    <h1 class="text-xl font-bold text-gray-900">기록장</h1>
    <p class="text-sm text-gray-500">첫 기술 카드를 만들어보세요.</p>
    <HealthStatus />
  </section>
</template>
