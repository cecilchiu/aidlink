<template>
  <n-form
    label-placement="left"
    style="max-width: 500px; margin: 40px auto;"
  >
    <div v-if="props.workerInfo" style="text-align: center;">
      <n-form-item label="姓名">
        <span>{{ props.workerInfo.name }}</span>
      </n-form-item>
      <n-form-item label="聯絡電話">
        <span>{{ props.workerInfo.contactPhone }}</span>
      </n-form-item>
    </div>
    <n-divider />
    <div style="text-align: center;">
      <n-space justify="center">
        <n-button type="primary" @click="issueWorkerCertificate">發放工作人員證</n-button>
        <n-button @click="prevStep">上一步</n-button>
      </n-space>
    </div>
  </n-form>
</template>

<script lang="ts" setup>
  import { ref, defineEmits, defineProps, PropType } from 'vue';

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

  const props = defineProps({
    workerInfo: {
      type: Object as PropType<Worker | null>,
      default: null,
    },
  });

  const emit = defineEmits(['prevStep', 'nextStep']);

  function prevStep() {
    emit('prevStep');
  }

  function issueWorkerCertificate() {
    emit('nextStep');
  }
</script>
