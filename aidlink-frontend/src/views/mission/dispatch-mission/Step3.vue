<template>
  <div style="max-width: 500px; margin: 40px auto; text-align: center;">
    <n-h2>完成發派</n-h2>
    <p>任務已成功發派！</p>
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
  .step-result {
    max-width: 560px;
    margin: 40px auto 0;

    ::v-deep(.n-result-content) {
      background-color: #fafafa;
      padding: 24px 40px;
    }

    .information {
      line-height: 22px;

      .ant-row:not(:last-child) {
        margin-bottom: 24px;
      }
    }

    .money {
      font-family: 'Helvetica Neue', sans-serif;
      font-weight: 500;
      font-size: 20px;
      line-height: 14px;
    }
  }
</style>
