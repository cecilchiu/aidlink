<template>
  <n-form
    label-placement="left"
    style="max-width: 500px; margin: 40px auto;"
  >
    <div v-if="props.volunteerInfo" style="text-align: center;">
      <n-form-item label="姓名">
        <span>{{ props.volunteerInfo.name }}</span>
      </n-form-item>
      <n-form-item label="聯絡電話">
        <span>{{ props.volunteerInfo.contactPhone }}</span>
      </n-form-item>
    </div>
    <n-divider />

    <n-h3 v-if="props.recommendedTasks.length > 0">推薦任務</n-h3>
    <n-alert v-if="props.recommendationMessage" title="推薦說明" type="info" closable style="margin-bottom: 16px;">
      {{ props.recommendationMessage }}
    </n-alert>
    <n-list hoverable clickable v-if="props.recommendedTasks.length > 0">
      <n-list-item v-for="mission in props.recommendedTasks" :key="mission.id">
        <n-thing :title="mission.title" :description="mission.address">
          <template #header-extra>
            <n-tag type="info" size="small" class="mr-2">{{ categoryMap[mission.category] || mission.category }}</n-tag>
            <n-tag :type="statusMap[mission.status]?.type || 'default'" size="small">{{ statusMap[mission.status]?.label || mission.status }}</n-tag>
          </template>
          <div class="mission-details">
            <p><n-icon size="16"><TimeOutline /></n-icon> {{ formatDateTime(mission.startTime) }}</p>
            <p><n-icon size="16"><PeopleOutline /></n-icon> 志工需求</p>
            <p class="text-red-500">還缺 {{ mission.peopleNeeded - mission.currentPeople }} 位志工</p>
            <p><n-icon size="16"><LocationOutline /></n-icon> 集合: {{ mission.address }}</p>
          </div>
          <template #action>
            <div class="flex items-center justify-between w-full">
              <n-progress
                type="line"
                :percentage="(mission.currentPeople / mission.peopleNeeded) * 100"
                :indicator-placement="'inside'"
                processing
                :height="18"
                class="flex-1 mr-4"
              >
                {{ mission.currentPeople }}/{{ mission.peopleNeeded }}
              </n-progress>
              <n-button :type="selectedMissionId === mission.id ? 'success' : 'primary'" size="small" @click="selectMission(mission)">
                {{ selectedMissionId === mission.id ? '已選擇' : '選擇任務' }}
              </n-button>
            </div>
          </template>
        </n-thing>
      </n-list-item>
    </n-list>
    <n-empty v-else description="沒有推薦任務"></n-empty>

    <n-divider />
    <div style="text-align: center;">
      <n-space justify="center">
        <n-button type="primary" @click="nextStep">發派任務</n-button>
        <n-button @click="prevStep">上一步</n-button>
      </n-space>
    </div>
  </n-form>
</template>

<script lang="ts" setup>
  import { ref, defineEmits, defineProps, PropType } from 'vue';
  import { NForm, NFormItem, NDivider, NSpace, NButton, NTag, NList, NListItem, NThing, NProgress, NIcon, NH3, NEmpty, useMessage, NAlert } from 'naive-ui';
  import { LocationOutline, PeopleOutline, TimeOutline } from '@vicons/ionicons5';

  const message = useMessage(); // Initialize useMessage

  const selectedMissionId = ref<number | null>(null); // To track selected mission ID

  // Helper functions and maps (copied from mission-list/index.vue for consistency)
  const formatDateTime = (dateTimeString: string) => {
    const date = new Date(dateTimeString);
    const month = date.getMonth() + 1;
    const day = date.getDate();
    const hours = date.getHours().toString().padStart(2, '0');
    const minutes = date.getMinutes().toString().padStart(2, '0');
    return `${month}/${day} ${hours}:${minutes}`;
  };

  const statusMap = {
    PENDING_VERIFICATION: { label: '待核實', type: 'info' },
    OPEN: { label: '開放中', type: 'success' },
    IN_PROGRESS: { label: '進行中', type: 'warning' },
    FULL: { label: '已滿員', type: 'error' },
    COMPLETED: { label: '已完成', type: 'default' },
    EXPIRED: { label: '已逾時', type: 'error' },
    CANCELLED: { label: '已取消', type: 'error' },
  };

  const categoryMap = {
    ENVIRONMENTAL_CLEANUP: '環境清理',
    MATERIAL_HANDLING: '物資搬運',
    SIMPLE_REPAIRS: '簡易修繕',
    CARE_VISITS: '關懷訪視',
    PET_RESCUE: '寵物救援',
  };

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

  const props = defineProps({
    volunteerInfo: {
      type: Object as PropType<VolunteerInfo | null>,
      default: null,
    },
    recommendedTasks: {
      type: Array as PropType<RecommendedTask[]>,
      default: () => [],
    },
    recommendationMessage: {
      type: String,
      default: '',
    },
  });

  const emit = defineEmits(['prevStep', 'nextStep']);

  function prevStep() {
    emit('prevStep');
  }

  function selectMission(mission: RecommendedTask) {
    selectedMissionId.value = mission.id;
    console.log('Selected Mission ID:', selectedMissionId.value);
  }

  async function nextStep() {
    if (!selectedMissionId.value) {
      message.error('請選擇一個任務！');
      return;
    }

    if (!props.volunteerInfo?.contactPhone) {
      message.error('無法獲取志工聯絡電話！');
      return;
    }

    const taskId = selectedMissionId.value;
    const phone = props.volunteerInfo.contactPhone;
    const token = localStorage.getItem('accessToken'); // Assuming token is stored in localStorage

    if (!token) {
      message.error('無法獲取登入資訊，請重新登入。');
      return;
    }

    try {
      const response = await fetch(`/aidlink-api/api/demands/on-broad?taskId=${taskId}&phone=${phone}`, {
        method: 'GET',
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json',
        },
      });

      if (!response.ok) {
        const errorText = await response.text();
        console.error('API Error Response:', errorText);
        throw new Error(`任務發派失敗，狀態碼：${response.status} - ${errorText}`);
      }

      const result = await response.json();
      console.log('任務發派成功:', result);
      message.success('任務發派成功！');
      emit('nextStep'); // Advance to Step 3
    } catch (error: any) {
      console.error('發派任務失敗:', error);
      message.error(`發派任務失敗：${error.message}`);
    }
  }
</script>
