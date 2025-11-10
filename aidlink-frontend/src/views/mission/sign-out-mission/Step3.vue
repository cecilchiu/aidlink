<template>
  <div style="max-width: 500px; margin: 40px auto; text-align: center;">
    <n-h2>簽退任務完成</n-h2>
    <p>志工簽退作業已完成，感謝您的辛勞與付出！</p>
    <div style="margin-top: 20px;">
      <n-space justify="center">
        <n-button type="primary" @click="finish">完成</n-button>
        <n-button @click="prevStep">上一步</n-button>
      
</n-space>
    </div>
  </div>
</template>

<script lang="ts" setup>
  import { defineEmits, defineProps } from 'vue';
  import { NH2, NSpace, NButton } from 'naive-ui';

  const props = defineProps({
    // No props needed for a simple confirmation step
  });

  const emit = defineEmits(['finish', 'prevStep']);

  function finish() {
    emit('finish');
  }

  function prevStep() {
    emit('prevStep');
  }
</script>

<style lang="less" scoped>
</style>
