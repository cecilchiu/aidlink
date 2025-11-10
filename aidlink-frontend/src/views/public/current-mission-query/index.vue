<template>
  <div class="page-container">
    <div class="n-layout-page-header">
      <n-card :bordered="false" title="查詢當前任務">
        <span v-if="displayMode === 'qrcode'">請使用您的行動裝置掃描 QR Code 以查詢當前任務。</span>
        <span v-else>以下是您的當前任務列表。</span>
      </n-card>
    </div>

    <!-- QR Code Display -->
    <div v-if="displayMode === 'qrcode'" class="qrcode-container">
      <div class="login-welcome">請使用您的手機掃描 QR Code 查詢</div>
      <div class="qrcode-login-container">
        <div class="qrcode-wrapper">
          <n-spin :show="isLoadingQrCode">
            <img v-if="qrCodeSrc" :src="qrCodeSrc" alt="QR Code" class="qrcode-image" />
            <div v-else class="qrcode-placeholder">
              <n-empty description="QR Code 載入中或載入失敗"></n-empty>
            </div>
          </n-spin>
        </div>
        <p class="qrcode-countdown" v-if="!isLoadingQrCode && qrCodeSrc">QR Code 將在 {{ countdown }} 秒後刷新</p>
        <div v-if="authUri" class="mt-4">
          <a :href="authUri" target="_blank">
            <n-button type="primary">前往皮夾app驗證身分</n-button>
          </a>
        </div>
      </div>
    </div>

    <!-- Recommended Tasks Display -->
    <div v-else>
      <n-card :bordered="true" class="mt-4 proCard">
        <n-list hoverable clickable>
          <n-list-item v-for="mission in recommendedTasks" :key="mission.id">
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
                  <n-button type="primary" size="small" @click="viewDetails(mission)">查看細節</n-button>
                </div>
              </template>
            </n-thing>
          </n-list-item>
        </n-list>
      </n-card>
    </div>

    <!-- Mission Details Modal -->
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
        </n-thing>
        <template #footer>
          <n-button @click="showModal = false">關閉</n-button>
        </template>
      </n-card>
    </n-modal>

  </div>
</template>

<script lang="ts" setup>
import { ref, onMounted, onUnmounted } from 'vue';
import { useMessage, NCard, NSpin, NEmpty, NList, NListItem, NThing, NTag, NIcon, NProgress, NButton, NModal } from 'naive-ui';
import { 
  LocationOutline, PeopleOutline, TimeOutline, WarningOutline, FlashOutline, PersonOutline, CallOutline, 
  ShieldCheckmarkOutline, DocumentTextOutline, CarOutline, LanguageOutline, CheckmarkCircleOutline, 
  CalendarOutline, InformationCircleOutline 
} from '@vicons/ionicons5';

const message = useMessage();

// Page display mode
const displayMode = ref('qrcode'); // 'qrcode' or 'results'

// QR Code related state
const authUri = ref('');
const qrCodeSrc = ref('');
const currentTransactionId = ref('');
const isLoadingQrCode = ref(false);
const countdown = ref(60);
let timerInterval: number | null = null;
let pollingInterval: number | null = null;

// Mission list related state
const recommendedTasks = ref([]);
const showModal = ref(false);
const selectedMission = ref(null);

const stopPolling = () => {
  if (pollingInterval) {
    clearInterval(pollingInterval);
    pollingInterval = null;
  }
};

const clearSession = () => {
  sessionStorage.removeItem('qrSession');
  stopPolling();
  if (timerInterval) {
    clearInterval(timerInterval);
  }
}

  const startPollingForToken = () => {
    stopPolling();
    if (!currentTransactionId.value) {
      console.error('No transactionId available for polling.');
      return;
    }
  pollingInterval = setInterval(async () => {
    if (!currentTransactionId.value) {
      stopPolling();
      return;
    }
    try {
      const pollingResponse = await fetch(`/aidlink-api/api/verifications/volunteer/mission/result/${currentTransactionId.value}`);
      if (!pollingResponse.ok) {
        throw new Error(`HTTP error! status: ${pollingResponse.status}`);
      }
      const pollingData = await pollingResponse.json();

      if (pollingData.status === 'SUCCESS') {
        clearSession();
        message.destroyAll();
        message.success('查詢成功！為您推薦以下任務。');
        
        const categoryMap = {
          ENVIRONMENTAL_CLEANUP: '環境清理',
          MATERIAL_HANDLING: '物資搬運',
          SIMPLE_REPAIRS: '簡易修繕',
          CARE_VISITS: '關懷訪視',
          PET_RESCUE: '寵物救援',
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

        recommendedTasks.value = pollingData.recommendedTasks.map(mission => ({
          ...mission,
          displayStatus: statusMap[mission.status]?.label || mission.status,
          statusType: statusMap[mission.status]?.type || 'default',
          displayCategory: categoryMap[mission.category] || mission.category,
          displayProfessionalLicense: mapCodesToNames(mission.professionalLicense, professionalLicenseMap),
          displayDriverLicense: mapCodesToNames(mission.driverLicense, driverLicenseMap),
          displayLanguage: mapCodesToNames(mission.language, languageMap),
        }));

        displayMode.value = 'results';

      } else if (pollingData.status === 'PENDING') {
        // Continue polling
      } else {
        clearSession();
        message.error(`查詢失敗: ${pollingData.status}，將為您產生新的 QR Code。`);
        setTimeout(fetchQrCode, 2000); // Fetch a new QR code on other statuses after a short delay
      }
    } catch (error) {
      console.error('Error polling for mission result:', error);
      // Do not clear session here, to allow resume on network error
    }
  }, 3000);
};

const fetchQrCode = async () => {
  isLoadingQrCode.value = true;
  qrCodeSrc.value = '';
  currentTransactionId.value = '';
  authUri.value = '';
  if (timerInterval) {
    clearInterval(timerInterval);
    timerInterval = null;
  }
  stopPolling();

  try {
    const response = await fetch('/aidlink-api/api/verifications/volunteer/mission/current-request');
    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`);
    }
    const data = await response.json();
    
    // Set refs
    authUri.value = data.authUri;
    qrCodeSrc.value = data.qrcodeImage;
    currentTransactionId.value = data.transactionId;

    // Store session
    const sessionData = { 
      transactionId: data.transactionId, 
      timestamp: Date.now(),
      qrCodeSrc: data.qrcodeImage,
      authUri: data.authUri,
    };
    sessionStorage.setItem('qrSession', JSON.stringify(sessionData));

    startCountdown(60);
    startPollingForToken();
  } catch (error) {
    console.error('Error fetching QR Code:', error);
    message.error('獲取 QR Code 失敗，請稍後再試。');
  } finally {
    isLoadingQrCode.value = false;
  }
};

const startCountdown = (seconds: number) => {
  if (timerInterval) {
    clearInterval(timerInterval);
  }
  countdown.value = seconds;
  timerInterval = setInterval(() => {
    if (countdown.value > 0) {
      countdown.value--;
    } else {
      clearInterval(timerInterval as number);
      timerInterval = null;
      // On timeout, clear session and fetch new code
      clearSession();
      message.info('QR Code 已過期，正在為您產生新的 QR Code。');
      fetchQrCode();
    }
  }, 1000);
};

// Mission Details Logic
const viewDetails = (mission) => {
  selectedMission.value = mission;
  showModal.value = true;
};

const formatDateTime = (dateTimeString: string) => {
  if (!dateTimeString) return 'N/A';
  const date = new Date(dateTimeString);
  const month = date.getMonth() + 1;
  const day = date.getDate();
  const hours = date.getHours().toString().padStart(2, '0');
  const minutes = date.getMinutes().toString().padStart(2, '0');
  return `${month}/${day} ${hours}:${minutes}`;
};

// Mappings for enums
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

onMounted(() => {
  const storedSession = sessionStorage.getItem('qrSession');
  if (storedSession) {
    const sessionData = JSON.parse(storedSession);
    const elapsedTime = Date.now() - sessionData.timestamp;

    if (elapsedTime < 60000) { // Less than 60 seconds
      message.info('已恢復先前的查詢狀態，繼續為您輪詢結果...');
      
      // Restore UI
      currentTransactionId.value = sessionData.transactionId;
      qrCodeSrc.value = sessionData.qrCodeSrc;
      authUri.value = sessionData.authUri;

      // Restore timers and polling
      const remainingTime = Math.round((60000 - elapsedTime) / 1000);
      startCountdown(remainingTime > 0 ? remainingTime : 0);
      startPollingForToken();
      isLoadingQrCode.value = false;
    } else {
      // Session expired, fetch a new one
      sessionStorage.removeItem('qrSession');
      fetchQrCode();
    }
  } else {
    // No session, fresh start
    fetchQrCode();
  }
});

onUnmounted(() => {
  if (timerInterval) clearInterval(timerInterval);
  stopPolling();
});

</script>

<style lang="less" scoped>
.page-container {
  padding: 16px;
  background-color: #f5f7f9;
}

.qrcode-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  margin-top: 40px;
}

.login-welcome {
  text-align: center;
  font-size: 14px;
  color: #606266;
  margin-bottom: 30px;
  margin-top: 20px;
}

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
    .n-icon {
      margin-right: 8px;
    }
  }
  .text-red-500 {
    color: #ef4444;
  }
}
</style>