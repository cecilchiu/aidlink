<template>
  <n-modal v-model:show="show" preset="card" style="width: 400px" title="請掃描 QR Code">
    <div style="text-align: center;">
      <img :src="qrCode" alt="QR Code" style="max-width: 100%; height: auto;" />
      <p style="margin-top: 16px;">請使用您的數位皮夾 App 掃描此 QR Code。</p>
      <n-button type="primary" @click="handleDeepLink" style="margin-top: 16px;">
        開啟數位皮夾 App
      </n-button>
    </div>
  </n-modal>
</template>

<script lang="ts" setup>
import { defineProps, defineEmits, computed } from 'vue';

const props = defineProps({
  show: {
    type: Boolean,
    required: true,
  },
  qrCode: {
    type: String,
    default: '',
  },
  deepLink: {
    type: String,
    default: '',
  },
});

const emit = defineEmits(['update:show']);

// Use a computed property to allow v-model usage
const show = computed({
  get: () => props.show,
  set: (value) => emit('update:show', value),
});

const handleDeepLink = () => {
  if (props.deepLink) {
    window.location.href = props.deepLink;
  }
};
</script>
