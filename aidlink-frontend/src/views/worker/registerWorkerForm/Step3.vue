<template>
  <div style="max-width: 500px; margin: 40px auto; text-align: center;">
    <n-h2>發放工作人員證</n-h2>
    <p>請掃描下方 QR Code 以領取您的工作人員證。</p>
    <div v-if="vcQrcode" style="margin: 20px auto;">
      <img :src="vcQrcode" alt="VC QR Code" style="width: 250px; height: 250px; border: 1px solid #eee; padding: 10px; background-color: #fff; box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05); display: block; margin: 0 auto;" />
    </div>
    <div v-else style="margin: 20px auto;">
      <n-spin size="large" />
      <p>正在產生工作人員證 QR Code...</p>
    </div>
    <div style="margin-top: 20px;">
      <n-space justify="center">
        <n-button type="primary" @click="finish">完成</n-button>
        <n-button @click="prevStep">上一步</n-button>
      </n-space>
    </div>
  </div>
</template>

<script lang="ts" setup>
  import { defineEmits, defineProps, ref, onMounted } from 'vue';
  import { useAuthStore } from '@/store/modules/auth';
  import { NSpin, NH2, NSpace, NButton } from 'naive-ui';

  const props = defineProps({
    workerId: {
      type: String,
      default: '',
    },
    vcQrcodeImage: {
      type: String,
      default: '',
    },
  });

  const emit = defineEmits(['finish', 'prevStep']);

  const vcQrcode = ref('');
  const authStore = useAuthStore();

  const fetchVcQrcode = async () => {
    if (!props.workerId) {
      console.error('Worker ID is missing for VC issuance.');
      return;
    }
    const token = authStore.getToken;
    if (!token) {
      console.error('No token available for VC issuance.');
      return;
    }

    try {
      const response = await fetch(`/aidlink-api/api/workers/${props.workerId}/issue-vc`, {
        method: 'POST',
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json',
        },
      });

      if (!response.ok) {
        const errorText = await response.text();
        console.error('API Error Response for issue-vc:', errorText);
        throw new Error(`VC issuance failed with status ${response.status}: ${errorText}`);
      }

      const data = await response.json();
      console.log('VC Issue API response data:', data);
      vcQrcode.value = data.qrCode;
    } catch (error) {
      console.error('Error fetching VC QR code:', error);
    }
  };

  onMounted(() => {
    console.log('Step3 received workerId:', props.workerId);
    fetchVcQrcode();
  });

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
