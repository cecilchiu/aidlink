<template>
  <n-form
    label-placement="left"
    style="margin: 40px auto;"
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

    <n-h3 v-if="props.recommendedTasks.length > 0">當前任務</n-h3>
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
              <n-button type="primary" size="small" @click="viewDetails(mission)">
                查看細節
              </n-button>
            </div>
          </template>
        </n-thing>
      </n-list-item>
    </n-list>
    <n-empty v-else description="沒有當前任務"></n-empty>

    <n-divider />

    <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px;">
      <n-h3 style="margin: 0;">物資列表</n-h3>
      <n-input
        v-model:value="searchTerm"
        placeholder="搜尋物資名稱"
        clearable
        style="width: 240px;"
      />
    </div>
    <BasicTable
      :columns="tableColumns"
      :data-source="filteredInventoryItems"
      :pagination="false"
      :actionColumn="false"
      :scroll-x="830"
      :striped="true"
      :row-key="(row: ListData) => row.id"
    >
    </BasicTable>
    <n-empty v-if="filteredInventoryItems.length === 0" description="沒有物資資料"></n-empty>

    <n-divider />
    <div style="text-align: center;">
      <n-space justify="center">
        <n-button type="primary" @click="emit('nextStep')">完成發派</n-button>
        <n-button @click="prevStep">上一步</n-button>
      </n-space>
    </div>
  </n-form>

  <!-- Mission Details Modal -->
  <n-modal v-model:show="showModal" preset="dialog" title="任務詳細資訊" :mask-closable="false" style="width: 900px;">
    <n-card :bordered="false" role="dialog" aria-modal="true" v-if="selectedMission">
      <n-thing :title="selectedMission.title" :description="selectedMission.address">
        <template #header-extra>
          <n-tag type="info" size="small" class="mr-2">{{ categoryMap[selectedMission.category] || selectedMission.category }}</n-tag>
          <n-tag :type="statusMap[selectedMission.status]?.type || 'default'" size="small">{{ statusMap[selectedMission.status]?.label || selectedMission.status }}</n-tag>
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
          <p><n-icon size="16"><WarningOutline /></n-icon> 難度等級: {{ selectedMission.effortLevel }}</p>
          <p><n-icon size="16"><FlashOutline /></n-icon> 所需技能: {{ selectedMission.skills.join(', ') || '無' }}</p>
          <p><n-icon size="16"><PersonOutline /></n-icon> 聯絡人: {{ selectedMission.contactPerson }}</p>
          <p><n-icon size="16"><CallOutline /></n-icon> 聯絡電話: {{ selectedMission.contactPhone }}</p>
          <p><n-icon size="16"><ShieldCheckmarkOutline /></n-icon> 安全注意事項: {{ selectedMission.safetyNotes || '無' }}</p>
          <p><n-icon size="16"><DocumentTextOutline /></n-icon> 專業證照: {{ mapCodesToNames(selectedMission.professionalLicense, professionalLicenseMap) }}</p>
          <p><n-icon size="16"><CarOutline /></n-icon> 駕照: {{ mapCodesToNames(selectedMission.driverLicense, driverLicenseMap) }}</p>
          <p><n-icon size="16"><LanguageOutline /></n-icon> 語言: {{ mapCodesToNames(selectedMission.language, languageMap) }}</p>
          <p><n-icon size="16"><CheckmarkCircleOutline /></n-icon> 現場安全: {{ selectedMission.siteSafe ? '是' : '否' }}</p>
          <p><n-icon size="16"><CalendarOutline /></n-icon> 建立時間: {{ formatDateTime(selectedMission.createdAt) }}</p>
          <p><n-icon size="16"><CalendarOutline /></n-icon> 更新時間: {{ formatDateTime(selectedMission.updatedAt) }}</p>
          <p><n-icon size="16"><InformationCircleOutline /></n-icon> 任務描述: {{ selectedMission.description }}</p>
        </div>
      </n-thing>
      <template #footer>
        <n-button @click="showModal = false">關閉</n-button>
      </template>
    </n-card>
  </n-modal>

  <!-- Dispatch Supplies Modal -->
  <n-modal v-model:show="showDispatchModal" preset="dialog" title="發派物資">
          <div v-if="currentItem">
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; margin-top: 20px;">
              <span style="font-weight: bold;">物資名稱</span>
              <span>{{ currentItem.itemName }}</span>
            </div>
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px;">
              <span style="font-weight: bold;">當前庫存</span>
              <span>{{ currentItem.currentStock }} {{ currentItem.unit }}</span>
            </div>
            <n-form ref="formRef">        <n-form-item :show-label="false" :show-feedback="true" :rule="dispatchCountRule">
          <div style="flex: 1; display: flex; justify-content: space-between; align-items: center;">
            <span style="font-weight: bold;">發派數量</span>
            <n-input-number v-model:value="dispatchCount" placeholder="請輸入數量" :min="1" :max="currentItem.value?.currentStock" :default-value="1" />
          </div>
        </n-form-item>
      </n-form>
    </div>
    <template #action>
      <n-button @click="showDispatchModal = false">取消</n-button>
      <n-button type="primary" @click="confirmDispatch">確認發派</n-button>
    </template>
  </n-modal>

</template>

<script lang="ts" setup>
  import { ref, defineEmits, defineProps, PropType, computed, h } from 'vue';
  import { NForm, NFormItem, NDivider, NSpace, NButton, NCard, NTag, NList, NListItem, NThing, NProgress, NIcon, NH3, NEmpty, useMessage, NModal, NInput, NInputNumber } from 'naive-ui';
  import { 
    LocationOutline, PeopleOutline, TimeOutline, WarningOutline, FlashOutline, PersonOutline, CallOutline, 
    ShieldCheckmarkOutline, DocumentTextOutline, CarOutline, LanguageOutline, CheckmarkCircleOutline, 
    CalendarOutline, InformationCircleOutline 
  } from '@vicons/ionicons5';
  import { BasicTable, BasicColumn } from '@/components/Table'; // Import BasicTable
  import { columns as importedColumns, ListData } from './columns'; // Import columns and ListData

  const message = useMessage(); // Initialize useMessage

  const showModal = ref(false);
  const selectedMission = ref<RecommendedTask | null>(null);
  const searchTerm = ref('');

  // Dispatch Supplies State
  const showDispatchModal = ref(false);
  const currentItem = ref<ListData | null>(null);
  const dispatchCount = ref<number | null>(null);
  const formRef = ref(null);

  const dispatchCountRule = {
    validator: (rule, value) => {
      if (value === null || value === undefined || value === '') {
        return new Error('請輸入發派數量');
      }
      if (typeof value !== 'number' || value <= 0) {
        return new Error('發派數量必須是正數');
      }
      if (currentItem.value && value > currentItem.value.currentStock) {
        return new Error('發派數量不能超過當前庫存');
      }
      return true;
    },
  };

  function openDispatchModal(item: ListData) {
    currentItem.value = item;
    dispatchCount.value = 1; // Initialize to 1
    showDispatchModal.value = true;
  }

  async function confirmDispatch() {
    try {
      await formRef.value?.validate(); // Manually trigger validation

      // If validation passes, proceed with dispatch logic
      if (!currentItem.value || dispatchCount.value === null) { // Check for null explicitly
        message.error('物資資料不完整，無法發派！');
        return;
      }

      const itemId = currentItem.value.id;
      const count = dispatchCount.value;
      const token = localStorage.getItem('accessToken');

      if (!token) {
        message.error('無法獲取登入資訊，請重新登入。');
        return;
      }

      const response = await fetch(`/aidlink-api/api/inventory/adjust/inventory?id=${itemId}&status=DEDUCT&count=${count}`, {
        method: 'GET', // Changed from POST to GET
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json',
        },
        // No body needed for query parameters
      });

      if (!response.ok) {
        const errorText = await response.text();
        console.error('API Error Response:', errorText);
        throw new Error(`發派失敗，狀態碼：${response.status} - ${errorText}`);
      }

      const result = await response.json();
      console.log('發派成功:', result);
      message.success('物資發派成功！');
      showDispatchModal.value = false;
      emit('updateInventory', { itemId, deductedCount: count });

    } catch (errors) {
      if (errors instanceof Error) {
        message.error(`發派失敗：${errors.message}`);
      } else {
        console.error('Validation failed:', errors);
        message.error('請檢查發派數量！'); // Generic error message for validation failure
      }
    }
  }

  const tableColumns = computed(() => {
    return [
      ...importedColumns,
      {
        title: '操作',
        key: 'action',
        width: 80,
        align: 'center',
        fixed: 'right',
        render(record) {
          return h(
            NButton,
            {
              size: 'small',
              type: 'primary',
              onClick: () => openDispatchModal(record),
            },
            { default: () => '發派' }
          );
        },
      } as BasicColumn<ListData>,
    ];
  });


  // Helper functions and maps
  const formatDateTime = (dateTimeString: string) => {
    if (!dateTimeString) return 'N/A';
    const date = new Date(dateTimeString);
    const month = date.getMonth() + 1;
    const day = date.getDate();
    const hours = date.getHours().toString().padStart(2, '0');
    const minutes = date.getMinutes().toString().padStart(2, '0');
    return `${month}/${day} ${hours}:${minutes}`;
  };

  const statusMap = {
    PENDING_VERIFICATION: { label: '待審核', type: 'info' },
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

  const professionalLicenseMap: Record<number, string> = {
    1: '醫療與健康', 2: '法律服務', 3: '金融與會計', 4: '工程與建築', 5: '資訊技術與軟體',
    6: '教育領域', 7: '房地產', 8: '技術行業', 9: '交通運輸', 10: '公共安全',
  };
  const languageMap: Record<number, string> = {
    1: '國語', 2: '臺灣閩南語', 3: '客家語', 4: '臺灣原住民族語', 5: '英語', 6: '日語',
  };
  const driverLicenseMap: Record<number, string> = {
    1: '普通小型車', 2: '普通重型機車', 3: '大型重型機車', 4: '普通大貨車', 5: '普通大客車', 6: '職業聯結車',
  };

  const mapCodesToNames = (codes: string | number | null, map: Record<number, string>) => {
    if (codes === null || codes === undefined || codes === '') return '無';
    if (typeof codes === 'number') return map[codes] || '未知';
    if (typeof codes === 'string') {
      return codes.split(',').map(codeStr => {
        const code = parseInt(codeStr.trim());
        return map[code] || codeStr.trim();
      }).join(', ');
    }
    return '無';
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
    inventoryItems: {
      type: Array as PropType<ListData[]>,
      default: () => [],
    },
  });

  const filteredInventoryItems = computed(() => {
    if (!searchTerm.value) {
      return props.inventoryItems;
    }
    return props.inventoryItems.filter(item =>
      item.itemName.toLowerCase().includes(searchTerm.value.toLowerCase())
    );
  });

  const emit = defineEmits(['prevStep', 'nextStep', 'updateInventory']);

  function prevStep() {
    emit('prevStep');
  }

  function viewDetails(mission: RecommendedTask) {
    selectedMission.value = mission;
    showModal.value = true;
  }
</script>

<style lang="less" scoped>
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

.mission-details-modal {
  p {
    display: flex;
    align-items: center;
    margin-bottom: 8px;
    font-size: 14px;
    line-height: 1.6;
    .n-icon {
      margin-right: 8px;
    }
  }
  .text-red-500 {
    color: #ef4444;
  }
}

:deep(.n-data-table-base-table-body) {
  max-height: 400px !important;
}
</style>
