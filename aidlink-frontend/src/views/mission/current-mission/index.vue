<template>
  <div class="page-container">
    <div class="n-layout-page-header">
      <n-card :bordered="false" title="當前任務列表">
        點擊任務可查看詳情，點擊狀態可根據狀態篩選任務，點擊更新狀態可以變更任務狀態
      </n-card>
    </div>

    <!-- Top Overview Section -->
    <n-grid cols="1 s:2 m:4 l:4 xl:4" responsive="screen" :x-gap="12" :y-gap="8" class="mt-4">
      <n-grid-item v-for="summary in statusSummaryList" :key="summary.status" @click="toggleStatusFilter(summary.status)">
        <NCard
          :title="summary.label"
          :segmented="{ content: true, footer: true }"
          size="small"
          :bordered="false"
          :class="{ 'selected-card': selectedStatuses.includes(summary.status) }"
        >
          <template #header-extra>
            <n-icon size="24" :color="summary.color">
              <component :is="summary.icon" />
            </n-icon>
          </template>
          <div class="flex justify-between px-1 py-1">
            <n-skeleton v-if="loading" :width="100" size="medium" />
            <CountTo v-else :startVal="1" :endVal="summary.count" class="text-3xl" />
          </div>
        </NCard>
      </n-grid-item>
    </n-grid>

    <!-- Mission Progress Bar -->
    <n-card :bordered="true" class="mt-4 proCard" title="任務完成率 (不含已取消)">
      <template #header-extra>
        <span class="text-gray-500">{{ missionCompletionText }}</span>
      </template>
      <n-progress
        type="line"
        :percentage="missionCompletionPercentage"
        :indicator-placement="'inside'"
        processing
        :height="18"
        style="font-size: 12px;"
      />
    </n-card>

    <!-- Mission List -->
    <n-card :bordered="true" class="mt-4 proCard">
      <n-list hoverable clickable>
        <n-list-item v-for="mission in missionList" :key="mission.id">
          <template #prefix>
            <n-icon size="24"><LocationOutline /></n-icon>
          </template>
          <n-thing :title="mission.title" :description="mission.address">
            <template #header-extra>
              <n-tag type="info" size="small" class="mr-2">{{ mission.displayCategory }}</n-tag>
              <n-tag :type="mission.statusType" size="small">{{ mission.displayStatus }}</n-tag>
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
                <n-button type="primary" size="small" @click="viewDetails(mission)" class="mr-2">查看細節</n-button>
                <n-dropdown trigger="click" :options="statusOptions" @select="(status) => handleStatusUpdate(status, mission)">
                  <n-button size="small">更新狀態</n-button>
                </n-dropdown>
              </div>
            </template>
          </n-thing>
        </n-list-item>
      </n-list>
    </n-card>

    <n-modal v-model:show="showModal" preset="dialog" title="任務詳細資訊" :mask-closable="false" style="width: 900px;">
      <n-card :bordered="false" role="dialog" aria-modal="true" v-if="selectedMission">
        <n-thing :title="selectedMission.title" :description="selectedMission.address">
          <template #header-extra>
            <n-tag type="info" size="small" class="mr-2">{{ selectedMission.displayCategory }}</n-tag>
            <n-tag :type="selectedMission.statusType" size="small">{{ selectedMission.displayStatus }}</n-tag>
          </template>

          <div class="mission-details-modal">
            <p><n-icon size="16"><TimeOutline /></n-icon> 開始時間: {{ formatDateTime(selectedMission.startTime) }}</p>
            <p><n-icon size="16"><TimeOutline /></n-icon> 結束時間: {{ formatDateTime(selectedMission.endTime) }}</p>
            <p><n-icon size="16"><PeopleOutline /></n-icon> 所需人數: {{ selectedMission.peopleNeeded }}</p>
            <p><n-icon size="16"><PeopleOutline /></n-icon> 目前人數: {{ selectedMission.currentPeople }}</p>
            <p class="text-red-500">還缺 {{ selectedMission.peopleNeeded - selectedMission.currentPeople }} 位志工</p>

            <div style="margin-top: 10px; margin-bottom: 10px;">
              <n-progress
                type="line"
                :percentage="(selectedMission.currentPeople / selectedMission.peopleNeeded) * 100"
                :indicator-placement="'inside'"
                processing
                :height="20"
              >
                {{ selectedMission.currentPeople }}/{{ selectedMission.peopleNeeded }}
              </n-progress>
            </div>
            <p><n-icon size="16"><LocationOutline /></n-icon> 集合地點: {{ selectedMission.address }}</p>
            <p><n-icon size="16"><WarningOutline /></n-icon> 體力需求: {{ displayEffortLevel(selectedMission.effortLevel) }}</p>
            <p><n-icon size="16"><FlashOutline /></n-icon> 所需技能: {{ displaySkills(selectedMission.skills) }}</p>
            <p><n-icon size="16"><PersonOutline /></n-icon> 聯絡人: {{ selectedMission.contactPerson }}</p>
            <p><n-icon size="16"><CallOutline /></n-icon> 聯絡電話: {{ selectedMission.contactPhone }}</p>
            <p><n-icon size="16"><ShieldCheckmarkOutline /></n-icon> 安全注意事項: {{ selectedMission.safetyNotes || '無' }}</p>
            <p><n-icon size="16"><DocumentTextOutline /></n-icon> 專業證照: {{ selectedMission.displayProfessionalLicense }}</p>
            <p><n-icon size="16"><CarOutline /></n-icon> 駕照: {{ selectedMission.displayDriverLicense }}</p>
            <p><n-icon size="16"><LanguageOutline /></n-icon> 語言: {{ selectedMission.displayLanguage }}</p>
            <p><n-icon size="16"><CheckmarkCircleOutline /></n-icon> 現場安全: {{ selectedMission.siteSafe ? '是' : '否' }}</p>
            <p><n-icon size="16"><CalendarOutline /></n-icon> 建立時間: {{ formatDateTime(selectedMission.createdAt) }}</p>
            <p><n-icon size="16"><CalendarOutline /></n-icon> 更新時間: {{ formatDateTime(selectedMission.updatedAt) }}</p>
            <p><n-icon size="16"><InformationCircleOutline /></n-icon> 任務描述: {{ selectedMission.description }}</p>
          </div>

          <n-divider />
          <n-h3>目前參與志工名單</n-h3>
          <BasicTable
            v-if="participatingVolunteers.length > 0"
            :columns="volunteerTableColumns"
            :data-source="participatingVolunteers"
            :pagination="false"
            :row-key="(row) => row.nationalIdNo"
          />
          <n-empty v-else description="目前沒有志工參與此任務"></n-empty>

        </n-thing>

        <template #footer>
          <n-button @click="showModal = false">關閉</n-button>
        </template>
      </n-card>
    </n-modal>
  </div>
</template>

<script lang="ts" setup>
import { ref, onMounted, computed } from 'vue';
import { NCard, NGrid, NGridItem, NIcon, NTag, NList, NListItem, NThing, NProgress, NButton, NModal, NDropdown, useMessage, NSkeleton } from 'naive-ui';
import { LocationOutline, PeopleOutline, TimeOutline, WarningOutline, FlashOutline, PersonOutline, CallOutline, ShieldCheckmarkOutline, DocumentTextOutline, CarOutline, LanguageOutline, CheckmarkCircleOutline, CalendarOutline, InformationCircleOutline, HourglassOutline, CheckmarkDoneCircleOutline, CloseCircleOutline } from '@vicons/ionicons5';
import { useRouter } from 'vue-router';
import { PageEnum } from '@/enums/pageEnum';
import { CountTo } from '@/components/CountTo/index';
import { BasicTable, BasicColumn } from '@/components/Table'; // Import BasicTable

const router = useRouter();
const message = useMessage();
const showModal = ref(false);
const selectedMission = ref(null);
const statusSummaryList = ref([]);
const selectedStatuses = ref([]); // new state for filters
const loading = ref(true);
const participatingVolunteers = ref([]);

const volunteerTableColumns: BasicColumn[] = [
  {
    title: '姓名',
    key: 'name',
    width: 100,
  },
  {
    title: '電話',
    key: 'contactPhone',
    width: 150,
  },
];

const missionCompletionPercentage = computed(() => {
  const totalMissions = statusSummaryList.value.reduce((sum, item) => sum + item.count, 0);
  const cancelledMissions = statusSummaryList.value.find(item => item.status === 'CANCELLED')?.count || 0;
  const totalRelevantMissions = totalMissions - cancelledMissions;
  if (totalRelevantMissions === 0) return 0;
  const completedMissions = statusSummaryList.value.find(item => item.status === 'COMPLETED')?.count || 0;
  return Math.round((completedMissions / totalRelevantMissions) * 100);
});

const missionCompletionText = computed(() => {
  const totalMissions = statusSummaryList.value.reduce((sum, item) => sum + item.count, 0);
  const cancelledMissions = statusSummaryList.value.find(item => item.status === 'CANCELLED')?.count || 0;
  const totalRelevantMissions = totalMissions - cancelledMissions;
  const completedMissions = statusSummaryList.value.find(item => item.status === 'COMPLETED')?.count || 0;
  return `${completedMissions}/${totalRelevantMissions}`;
});

const viewDetails = async (mission) => {
  selectedMission.value = mission;
  showModal.value = true;
  await fetchParticipatingVolunteers(mission.id); // Fetch volunteers when modal opens
};

const statusOptions = [
  { label: '待核實', key: 'PENDING_VERIFICATION' },
  { label: '開放中', key: 'OPEN' },
  { label: '進行中', key: 'IN_PROGRESS' },
  { label: '已滿員', key: 'FULL' },
  { label: '已完成', key: 'COMPLETED' },
  { label: '已逾時', key: 'EXPIRED' },
  { label: '已取消', key: 'CANCELLED' },
];

const statusMetaData = {
  PENDING_VERIFICATION: { label: '待核實', type: 'info', icon: HourglassOutline, color: '#2d8cf0' },
  OPEN: { label: '開放中', type: 'success', icon: LocationOutline, color: '#18a058' },
  IN_PROGRESS: { label: '進行中', type: 'warning', icon: PeopleOutline, color: '#f0a000' },
  FULL: { label: '已滿員', type: 'error', icon: WarningOutline, color: '#d03050' },
  COMPLETED: { label: '已完成', type: 'default', icon: CheckmarkDoneCircleOutline, color: '#999' },
  EXPIRED: { label: '已逾時', type: 'error', icon: TimeOutline, color: '#d03050' },
  CANCELLED: { label: '已取消', type: 'error', icon: CloseCircleOutline, color: '#d03050' },
};

// Legacy statusMap for the list items, can be merged with statusMetaData later if needed
const statusMap = {
  PENDING_VERIFICATION: { label: '待核實', type: 'info' },
  OPEN: { label: '開放中', type: 'success' },
  IN_PROGRESS: { label: '進行中', type: 'warning' },
  FULL: { label: '已滿員', type: 'error' },
  COMPLETED: { label: '已完成', type: 'default' },
  EXPIRED: { label: '已逾時', type: 'error' },
  CANCELLED: { label: '已取消', type: 'error' },
};

const handleStatusUpdate = async (newStatus: string, mission: any) => {
  const token = localStorage.getItem('accessToken');
  if (!token) {
    message.error('無法獲取登入資訊，請重新登入。');
    return;
  }

  try {
    const response = await fetch('/aidlink-api/api/demands/status', {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`,
      },
      body: JSON.stringify({ id: mission.id, status: newStatus }),
    });

    if (!response.ok) {
      if (response.status === 401) {
        message.error('登入已逾時，將為您跳轉到登入頁面。');
        setTimeout(() => {
          router.push(PageEnum.BASE_LOGIN);
        }, 1500);
        return; // Stop further execution
      }
      throw new Error(`API 請求失敗，狀態碼：${response.status}`);
    }

    const missionToUpdate = missionList.value.find(m => m.id === mission.id);
    if (missionToUpdate) {
      missionToUpdate.status = newStatus;
      missionToUpdate.displayStatus = statusMap[newStatus]?.label || newStatus;
      missionToUpdate.statusType = statusMap[newStatus]?.type || 'default';
    }

    message.success('任務狀態更新成功！');
    await fetchStatusSummary();

  } catch (error) {
    console.error('更新任務狀態失敗:', error);
    message.error(`更新失敗：${error.message}`);
  }
};

const toggleStatusFilter = (status: string) => {
  const index = selectedStatuses.value.indexOf(status);
  if (index > -1) {
    selectedStatuses.value.splice(index, 1); // Deselect
  } else {
    selectedStatuses.value.push(status); // Select
  }
  fetchMissionList(); // Refetch missions
};

// Placeholder mission data (will be replaced by API call later)
const missionList = ref([
  {
    id: 1,
    status: "PENDING_VERIFICATION",
    title: "中華路214號", // Using title for location as in screenshot
    description: "因本次颱風影響，社區後方的排水溝堵塞，大雨後水淹到腳踝，需要志工協助堆沙包以防水淹進家裡。",
    address: "某市某區平安里1鄰安康路100號",
    longitude: 121.5150000,
    latitude: 25.0470000,
    category: "ENVIRONMENTAL_CLEANUP",
    peopleNeeded: 5,
    currentPeople: 2, // Example current people
    effortLevel: "MEDIUM",
    skills: [],
    startTime: "2025-10-12T08:39:19", // Example from screenshot
    endTime: "2025-10-09T17:00:00",
    contactPerson: "林小姐",
    contactPhone: "0911222333",
    safetyNotes: "請自備雨鞋",
    professionalLicense: null,
    driverLicense: null,
    language: null,
    createdAt: "2025-10-23T00:01:32",
    updatedAt: "2025-10-23T00:01:32",
    siteSafe: true
  },
  {
    id: 2,
    status: "OPEN",
    title: "佛祖街118號旁邊排水溝",
    description: "因應地震開設的臨時避難所，湧入大量物資，急需志工協助分類、登記、並發放給有需要的民眾。需要有醫療背景的志工設立簡易救護站。",
    address: "某市某區體育館 (大愛路一段1號)",
    longitude: 121.5645000,
    latitude: 25.0340000,
    category: "MATERIAL_HANDLING",
    peopleNeeded: 10,
    currentPeople: 4,
    effortLevel: "LIGHT",
    skills: [
      "PET_CARE",
      "MEDICAL_BACKGROUND"
    ],
    startTime: "2025-10-11T18:45:50", // Example from screenshot
    endTime: "2025-10-10T17:00:00",
    contactPerson: "社會局王主任",
    contactPhone: "0922333444",
    safetyNotes: "現場人多，請注意個人物品",
    professionalLicense: null,
    driverLicense: null,
    language: null,
    createdAt: "2025-10-23T00:01:32",
    updatedAt: "2025-10-23T00:01:32",
    siteSafe: true
  },
  {
    id: 3,
    status: "OPEN",
    title: "中正路二段17巷15號",
    description: "描述",
    address: "中正路二段17巷15號",
    longitude: 121.5645000,
    latitude: 25.0340000,
    category: "MATERIAL_HANDLING",
    peopleNeeded: 5,
    currentPeople: 1,
    effortLevel: "LIGHT",
    skills: [],
    startTime: "2025-10-10T10:08:22", // Example from screenshot
    endTime: "2025-10-10T17:00:00",
    contactPerson: "社會局王主任",
    contactPhone: "0922333444",
    safetyNotes: "現場人多，請注意個人物品",
    professionalLicense: null,
    driverLicense: null,
    language: null,
    createdAt: "2025-10-23T00:01:32",
    updatedAt: "2025-10-23T00:01:32",
    siteSafe: true
  }
]);

const formatDateTime = (dateTimeString: string) => {
  const date = new Date(dateTimeString);
  const month = date.getMonth() + 1;
  const day = date.getDate();
  const hours = date.getHours().toString().padStart(2, '0');
  const minutes = date.getMinutes().toString().padStart(2, '0');
  return `${month}/${day} ${hours}:${minutes}`;
};

// Mappings for enums
const professionalLicenseMap: Record<number, string> = {
  1: '醫療與健康',
  2: '法律服務',
  3: '金融與會計',
  4: '工程與建築',
  5: '資訊技術與軟體',
  6: '教育領域',
  7: '房地產',
  8: '技術行業',
  9: '交通運輸',
  10: '公共安全',
};

const languageMap: Record<number, string> = {
  1: '國語',
  2: '臺灣閩南語',
  3: '客家語',
  4: '臺灣原住民族語',
  5: '英語',
  6: '日語',
};

const driverLicenseMap: Record<number, string> = {
  1: '普通小型車',
  2: '普通重型機車',
  3: '大型重型機車',
  4: '普通大貨車',
  5: '普通大客車',
  6: '職業聯結車',
};

const mapCodesToNames = (codes: string | number | null, map: Record<number, string>) => {
  if (codes === null || codes === undefined || codes === '') {
    return '無';
  }
  if (typeof codes === 'number') {
    return map[codes] || '未知';
  }
  if (typeof codes === 'string') {
    return codes.split(',').map(codeStr => {
      const code = parseInt(codeStr.trim());
      return map[code] || codeStr.trim();
    }).join(', ');
  }
  return '無';
};

const effortLevelMap: Record<string, string> = {
  LIGHT: '輕度',
  MEDIUM: '中度',
  HEAVY: '重度',
};

const displayEffortLevel = (level: string) => {
  return effortLevelMap[level] || level;
};

const skillsMap: Record<string, string> = {
  MEDICAL_BACKGROUND: '醫療背景',
  PLUMBING_ELECTRICAL: '水電技能',
  CHAINSAW_OPERATION: '操作電鋸',
  PET_CARE: '安撫寵物經驗',
  TRUCK_DRIVING: '駕駛貨車',
};

const displaySkills = (skills: string[]) => {
  if (!skills || skills.length === 0) return '無';
  return skills.map(skill => skillsMap[skill] || skill).join(', ');
};

const fetchStatusSummary = async () => {
  console.log('Fetching demand status summary...');
  loading.value = true;
  try {
    const response = await fetch('/aidlink-api/api/demands/status-summary');
    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`);
    }
    const data = await response.json();
    const apiCounts = new Map(data.map(item => [item.status, item.count]));

    statusSummaryList.value = Object.keys(statusMetaData).map(status => {
      const count = apiCounts.get(status) || 0;
      return {
        status,
        count,
        ...(statusMetaData[status] || { label: status, icon: WarningOutline, color: '#999' })
      };
    });

  } catch (error) {
    console.error('Error fetching demand status summary:', error);
  } finally {
    loading.value = false;
  }
};

const categoryMap = {
  ENVIRONMENTAL_CLEANUP: '環境清理',
  MATERIAL_HANDLING: '物資搬運',
  SIMPLE_REPAIRS: '簡易修繕',
  CARE_VISITS: '關懷訪視',
  PET_RESCUE: '寵物救援',
};

const fetchMissionList = async () => {
  let url = '/aidlink-api/api/demands';
  if (selectedStatuses.value.length > 0) {
    const params = new URLSearchParams();
    selectedStatuses.value.forEach(status => params.append('statuses', status));
    url += `?${params.toString()}`;
  }

  console.log(`Fetching mission list from: ${url}`);
  try {
    const missionListResponse = await fetch(url);
    if (!missionListResponse.ok) {
      throw new Error(`HTTP error! status: ${missionListResponse.status}`);
    }
    const missionListData = await missionListResponse.json();

    missionList.value = missionListData.map(mission => ({
      ...mission,
      displayStatus: statusMap[mission.status]?.label || mission.status,
      statusType: statusMap[mission.status]?.type || 'default',
      displayCategory: categoryMap[mission.category] || mission.category,
      displayProfessionalLicense: mapCodesToNames(mission.professionalLicense, professionalLicenseMap),
      displayDriverLicense: mapCodesToNames(mission.driverLicense, driverLicenseMap),
      displayLanguage: mapCodesToNames(mission.language, languageMap),
    }));

  } catch (error) {
    console.error('Error fetching mission list:', error);
  }
};

async function fetchParticipatingVolunteers(taskId: number) {
  participatingVolunteers.value = []; // Clear previous list
  const token = localStorage.getItem('accessToken');
  if (!token) {
    message.error('無法獲取登入資訊，請重新登入。');
    return;
  }
  try {
    const response = await fetch(`/aidlink-api/message/task-volunteers?taskId=${taskId}&status=ON_BOARD`, {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${token}`,
      },
    });
    if (!response.ok) {
      throw new Error(`API 請求失敗，狀態碼：${response.status}`);
    }
    const data = await response.json();
    participatingVolunteers.value = data;
  } catch (error) {
    console.error('獲取參與志工名單失敗:', error);
    message.error(`獲取參與志工名單失敗：${error.message}`);
  }
}


onMounted(async () => {
  await fetchStatusSummary();
  await fetchMissionList();
});
</script>
<style lang="less" scoped>
.overview-card {
  border: 1px solid #e0e0e0; /* Subtle border */
  border-left: 4px solid transparent; /* Keep the colored left border */
  border-radius: 8px; /* Rounded corners */
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05); /* Subtle shadow */
  transition: all 0.3s ease; /* Smooth transition for hover/focus */
  cursor: pointer;
  
  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1); /* Slightly more prominent shadow on hover */
    transform: translateY(-2px); /* Slight lift effect */
  }
}

.selected-card {
  border-color: #18a058; /* Use a theme color for the border */
  background-color: #f0f9f5; /* A light tint related to the theme color */
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.mission-details {
  p {
    display: flex;
    align-items: center;
    margin-bottom: 4px;
    .n-icon {
      margin-right: 8px;
    }
  }
  .text-red-500 {
    color: #ef4444;
  }
}

.proCard {
  // This is the class that might be causing the width issue.
  // For now, we'll keep it, but it might need adjustment later.
}

.mission-card {
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
    transform: translateY(-2px);
  }
}
.page-container {
  padding: 16px; // Example padding
}
</style>
