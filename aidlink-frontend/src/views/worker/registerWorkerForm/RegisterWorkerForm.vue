<template>
  <div>
    <div class="n-layout-page-header">
      <n-card :bordered="false" title="註冊工作人員">
        透過分步流程，引導使用者完成志工身分驗證與工作人員證發放。
      </n-card>
    </div>
    <n-card :bordered="false" class="mt-4 proCard">
      <n-space vertical class="steps" justify="center">
        <n-steps :current="currentTab" :status="currentStatus">
          <n-step title="驗證志工身分" description="請掃描 QR Code 以驗證身分" />
          <n-step title="確認身分資訊" description="確認您的身分資訊" />
          <n-step title="發放工作人員證" description="恭喜您，工作人員證已發放" />
        </n-steps>
        <step1 v-if="currentTab === 1" @next-step="nextStep" :qrcodeImage="qrcodeImage" :remainingTime="remainingTime" :isLoadingQrCode="isLoadingQrCode" />
        <step2 v-if="currentTab === 2" @next-step="nextStep" @prev-step="prevStep" :workerInfo="workerInfo" />
        <step3 v-if="currentTab === 3" @prev-step="prevStep" @finish="finish" :workerId="workerInfo?.id" :vcQrcodeImage="vcQrcodeImage" />
      </n-space>
    </n-card>
  </div>
</template>

<script lang="ts" setup>
  import { ref, watch, onUnmounted } from 'vue';
  import step1 from './Step1.vue';
  import step2 from './Step2.vue';
  import step3 from './Step3.vue';
  import { useAuthStore } from '@/store/modules/auth';

  interface EnrollmentResponse {
    transactionId: string;
    qrcodeImage: string;
    authUri: string;
  }

  interface Worker {
    id: number;
    name: string;
    contactPhone: string;
    status: string;
    workerVcTransactionId: string | null;
    workerVcCid: string | null;
    createdAt: string;
    updatedAt: string;
    workerId: string;
  }

  const currentTab = ref(1);
  const currentStatus = ref('process');

  const transactionId = ref('');
  const qrcodeImage = ref('');
  const authUri = ref('');
  const workerInfo = ref<Worker | null>(null);
  const vcQrcodeImage = ref('');

  const remainingTime = ref(60);
  let timerId: number | null = null;
  let pollingInterval: number | null = null;
  const isLoadingQrCode = ref(false);

  const stopPolling = () => {
    if (pollingInterval) {
      clearInterval(pollingInterval);
      pollingInterval = null;
    }
  };

  const authStore = useAuthStore();

  const fetchEnrollmentRequest = async () => {
    isLoadingQrCode.value = true;
    qrcodeImage.value = ''; // Clear previous QR code
    transactionId.value = ''; // Clear previous transaction ID
    if (timerId) {
      clearInterval(timerId);
      timerId = null;
    }

    const token = authStore.getToken;
    if (!token) {
      console.log('Token not yet available, delaying enrollment request.');
      isLoadingQrCode.value = false; // Ensure loading state is reset
      return;
    }

    try {
      const response = await fetch(`/aidlink-api/api/workers/enrollment-request?_t=${Date.now()}`, {
        method: 'GET',
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json',
        },
      });

      if (!response.ok) {
        const errorText = await response.text();
        console.error('API Error Response:', errorText);
        throw new Error(`API request failed with status ${response.status}: ${errorText}`);
      }

      const data = (await response.json()) as EnrollmentResponse;
      console.log('API response data:', data);
      transactionId.value = data.transactionId;
      qrcodeImage.value = data.qrcodeImage;
      authUri.value = data.authUri;
      startCountdown(); // Start countdown after successful fetch
      startPollingForVerification(); // Start polling after successful fetch
    } catch (error) {
      console.error('Error fetching enrollment request:', error);
    } finally {
      isLoadingQrCode.value = false;
    }
  };

  const startCountdown = () => {
    if (timerId) {
      clearInterval(timerId);
      console.log('Previous timer cleared.');
    }
    remainingTime.value = 60;
    console.log('Countdown started/reset to 60.');
    timerId = setInterval(() => {
      remainingTime.value--;
      console.log('Remaining time:', remainingTime.value);
      if (remainingTime.value <= 0) {
        clearInterval(timerId as number);
        timerId = null;
        console.log('Countdown reached 0, refreshing QR code.');
        fetchEnrollmentRequest(); // Refresh QR code
      }
    }, 1000);
  };

  const startPollingForVerification = () => {
    stopPolling(); // Ensure no duplicate polling
    if (!transactionId.value) {
      console.error('No transactionId available for polling.');
      return;
    }

    pollingInterval = setInterval(async () => {
      if (!transactionId.value) {
        stopPolling();
        return;
      }
      const token = authStore.getToken;
      if (!token) {
        console.error('No token available for polling.');
        stopPolling();
        return;
      }

      try {
        const pollingResponse = await fetch(`/aidlink-api/api/workers/enrollment/status/${transactionId.value}`, {
          method: 'GET',
          headers: {
            'Authorization': `Bearer ${token}`,
            'Content-Type': 'application/json',
          },
        });
        if (!pollingResponse.ok) {
          throw new Error(`HTTP error! status: ${pollingResponse.status}`);
        }
        const pollingData = await pollingResponse.json();
        console.log('Polling Response:', pollingData);

        if (pollingData.status === 'SUCCESS') {
          stopPolling();
          console.log('Enrollment verification successful!');
          workerInfo.value = pollingData.worker; // Store worker data
          nextStep(); // Advance to the next step
          console.log('Worker info passed to Step3:', workerInfo.value?.workerId);
        } else if (pollingData.status === 'PENDING') {
          // Continue polling
        } else {
          stopPolling();
          console.error(`Enrollment verification status abnormal: ${pollingData.status}`);
        }
      } catch (error) {
        console.error('Error polling for enrollment status:', error);
      }
    }, 3000); // Poll every 3 seconds
  };

  onUnmounted(() => {
    if (timerId) {
      clearInterval(timerId);
    }
    stopPolling();
  });

  watch(() => authStore.getToken, (newToken) => {
    if (newToken) {
      console.log('Token became available, fetching enrollment request.');
      fetchEnrollmentRequest();
    }
  }, { immediate: true });

  function nextStep() {
    if (currentTab.value < 3) {
      currentTab.value += 1;
      if (currentTab.value === 2) { // Moving from Step 1 to Step 2
        if (timerId) clearInterval(timerId);
        stopPolling();
      }
    }
  }

  function prevStep() {
    if (currentTab.value > 1) {
      currentTab.value -= 1;
      if (currentTab.value === 1) { // Moving back to Step 1
        fetchEnrollmentRequest(); // Restart QR code process
      }
    }
  }

  function finish() {
    currentTab.value = 1;
    fetchEnrollmentRequest(); // Restart QR code process
  }
</script>

<style lang="less" scoped>
  .steps {
    max-width: 750px;
    margin: 16px auto;
  }
</style>
