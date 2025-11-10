<template>
  <div class="flex flex-col items-center justify-center min-h-screen bg-gray-100">
    <n-result status="404" title="404 資源不存在" description="抱歉，您訪問的頁面不存在。">
      <template #footer>
        <n-button @click="goHome">返回首頁</n-button>
      </template>
    </n-result>
  </div>
</template>

<script lang="ts" setup>
  import { NResult, NButton } from 'naive-ui';
  import { useRouter } from 'vue-router';

  const router = useRouter();

  function goHome() {
    router.push('/');
  }
</script>

<style scoped>
  /* You can add some basic styling here if needed */
</style>
