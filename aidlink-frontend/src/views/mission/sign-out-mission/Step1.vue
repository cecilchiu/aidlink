<template>
  <div style="max-width: 500px; margin: 40px auto">
    <div class="qrcode-login-container">
      <div class="qrcode-wrapper">
        <n-spin :show="props.isLoadingQrCode">
          <img v-if="props.qrcodeImage" :src="props.qrcodeImage" alt="QR Code" class="qrcode-image" />
          <div v-else class="qrcode-placeholder">
            <n-empty description="QR Code 載入中或載入失敗"></n-empty>
          </div>
        
</n-spin>
      </div>
      <p class="qrcode-countdown" v-if="props.remainingTime > 0">QR Code 將於 {{ props.remainingTime }} 秒後刷新</p>
      <p class="qrcode-countdown" v-else>QR Code 已過期，正在重新整理...</p>
    </div>

  </div>
</template>

<script lang="ts" setup>
  import { defineEmits, defineProps } from 'vue';
  import { NSpin, NEmpty } from 'naive-ui';

  const props = defineProps({
    qrcodeImage: {
      type: String,
      default: '',
    },
    remainingTime: {
      type: Number,
      default: 0,
    },
    isLoadingQrCode: {
      type: Boolean,
      default: false,
    },
  });
  const emit = defineEmits(['nextStep']);
</script>

<style lang="less" scoped>
  .qrcode-login-container {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 20px 0;

    .qrcode-wrapper {
      margin-top: 20px;
      padding: 10px;
      border: 1px solid #eee;
      border-radius: 8px;
      background-color: #fff;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
    }

    .qrcode-image {
      width: 200px;
      height: 200px;
      display: block;
    }

    .qrcode-countdown {
      margin-top: 10px;
      font-size: 14px;
      color: #606266;
      text-align: center;
    }
  }
</style>
