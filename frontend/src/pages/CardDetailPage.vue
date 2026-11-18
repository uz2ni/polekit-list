<script setup lang="ts">
// 카드 상세: 기술명, 난이도, 고정 메모, 시도 횟수·결과별 개수, 기록 목록(커서 페이징), 기록 추가 (TODO: 카드·기록 작업)
defineProps<{ id: string }>()
</script>

<template>
  <section>
    <h1 class="text-xl font-bold text-gray-900">카드 상세</h1>
    <p class="mt-2 text-sm text-gray-500">카드 #{{ id }} · 준비 중이에요.</p>
  </section>
</template>
