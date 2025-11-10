<template>
  <div>
    <div class="n-layout-page-header">
      <n-card :bordered="false" title="志工任務簽退">
        透過此流程，引導工作人員完成志工身分驗證，確認任務資訊並進行簽退作業。
      </n-card>
    </div>
    <n-card :bordered="false" class="mt-4 proCard">
      <n-space vertical class="steps" justify="center">
        <n-steps :current="currentTab" :status="currentStatus">
          <n-step title="驗證志工身分" description="請掃描 QR Code 以驗證身分" />
          <n-step title="確認任務資訊及簽退" description="檢視志工與任務詳情，並進行簽退作業。" />
          <n-step title="簽退任務完成" description="志工簽退作業已完成" />
        </n-steps>
        <step1 v-if="currentTab === 1" @next-step="nextStep" :qrcodeImage="qrcodeImage" :remainingTime="remainingTime" :isLoadingQrCode="isLoadingQrCode" />
        <step2 v-if="currentTab === 2" @next-step="nextStep" @prev-step="prevStep" @update-inventory="handleUpdateInventory" :volunteerInfo="volunteerInfo" :inventory-items="inventoryItems" :recommended-tasks="recommendedTasks" :recommendationMessage="recommendationMessage" />
        <step3 v-if="currentTab === 3" @prev-step="prevStep" @finish="finish" />
      </n-space>
    </n-card>
  </div>
</template>

<script lang="ts" setup>
  import { ref, watch, onUnmounted, nextTick } from 'vue';
  import step1 from './Step1.vue';
  import step2 from './Step2.vue';
  import step3 from './Step3.vue';
  import { useAuthStore } from '@/store/modules/auth';

  interface EnrollmentResponse {
    transactionId: string;
    qrcodeImage: string;
    authUri: string;
  }

  interface VolunteerInfo {
    name: string;
    rocBirthday: string | null;
    registeredAddress: string;
    contactPhone: string;
    bloodType: string;
    nationalIdNo: string;
    professionalLicense: string;
    driverLicense: string;
    specialSkill: string;
    effortLevel: string;
    language: string;
    emergencyContact: string;
    emergencyContactPhone: string;
  }

  interface RecommendedTask {
    id: number;
    status: string;
    title: string;
    description: string;
    address: string;
    longitude: number;
    latitude: number;
    category: string;
    peopleNeeded: number;
    currentPeople: number;
    effortLevel: string;
    skills: string[];
    startTime: string;
    endTime: string;
    contactPerson: string;
    contactPhone: string;
    safetyNotes: string;
    professionalLicense: string;
    driverLicense: string;
    language: string;
    createdAt: string;
    updatedAt: string;
    siteSafe: boolean;
  }

  const currentTab = ref(1);
  const currentStatus = ref('process');

  const transactionId = ref('');
  const qrcodeImage = ref('');
  const authUri = ref('');
  const volunteerInfo = ref<VolunteerInfo | null>(null);
  const recommendedTasks = ref<RecommendedTask[]>([]);
  const inventoryItems = ref([]);
  const recommendationMessage = ref('');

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

    // const token = authStore.getToken; // Token is not needed for this public endpoint
    // if (!token) {
    //   console.log('Token not yet available, delaying enrollment request.');
    //   isLoadingQrCode.value = false; // Ensure loading state is reset
    //   return;
    // }

    try {
      const response = await fetch(`/aidlink-api/api/verifications/volunteer/mission/current-request?_t=${Date.now()}`, {
        method: 'GET',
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
        const pollingResponse = await fetch(`/aidlink-api/api/verifications/volunteer/mission/result/${transactionId.value}`, {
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
        console.log('Full Polling Data:', pollingData);
        console.log('Polling Response:', pollingData);
        console.log('Polling Data Status:', pollingData.status); // Added for debugging

        if (pollingData.status === 'SUCCESS') {
          stopPolling();
          console.log('Verification successful!');
          nextStep(); // Advance to the next step (Step 2)

          nextTick(() => {
            console.log('nextTick: Assigning data after Step2 is mounted.');
            volunteerInfo.value = pollingData.data; // Store volunteer data
            recommendedTasks.value = pollingData.recommendedTasks; // Store recommended tasks
            inventoryItems.value = pollingData.inventoryItems; // Store inventory items
            recommendationMessage.value = pollingData.message; // Store the recommendation message
            console.log('Recommendation Message Prop being sent:', recommendationMessage.value);
          });
        } else if (pollingData.status === 'PENDING') {
          // Continue polling
        } else {
          stopPolling();
          console.error(`Verification status abnormal: ${pollingData.status}`);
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

  const handleUpdateInventory = ({ itemId, deductedCount }) => {
    const itemIndex = inventoryItems.value.findIndex(item => item.id === itemId);
    if (itemIndex !== -1) {
      const updatedItems = [...inventoryItems.value]; // Create a shallow copy
      updatedItems[itemIndex] = {
        ...updatedItems[itemIndex],
        currentStock: updatedItems[itemIndex].currentStock - deductedCount,
      };
      inventoryItems.value = updatedItems; // Update the ref
      console.log(`Frontend inventory updated for item ${itemId}. New stock: ${inventoryItems.value[itemIndex].currentStock}`);
    }
  };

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
