<template>
  <div>
    <div class="n-layout-page-header">
      <n-card :bordered="false" title="建立人力需求">
        請填寫以下資訊，發布您的人力需求。
      </n-card>
    </div>
    <n-card :bordered="false" class="mt-4 proCard">
      <n-grid cols="1" responsive="screen">
        <n-grid-item>
          <n-form :label-width="120" :model="formValue" :rules="rules" label-placement="left" ref="formRef" class="py-8">
            <n-form-item label="需求標題" path="title">
              <n-input v-model:value="formValue.title" placeholder="請輸入需求標題" />
            </n-form-item>
            <n-form-item label="需求描述" path="description">
              <n-input v-model:value="formValue.description" type="textarea" placeholder="請詳細描述您的需求" />
            </n-form-item>
            <n-form-item label="地址" path="address">
              <n-input v-model:value="formValue.address" placeholder="請輸入需求地點的完整地址" />
            </n-form-item>
            <n-form-item label="類別" path="category">
              <n-select v-model:value="formValue.category" :options="categoryOptions" placeholder="請選擇需求類別" />
            </n-form-item>
            <n-form-item label="所需人數" path="peopleNeeded">
              <n-input-number v-model:value="formValue.peopleNeeded" :min="1" placeholder="請輸入所需人數" />
            </n-form-item>
            <n-form-item label="體能要求" path="effortLevel">
              <n-select v-model:value="formValue.effortLevel" :options="effortLevelOptions" placeholder="請選擇體能要求" />
            </n-form-item>
            <n-form-item label="所需技能" path="skills">
              <n-select v-model:value="formValue.skills" :options="skillsOptions" multiple placeholder="可多選" />
            </n-form-item>
            <n-form-item label="開始時間" path="startTime">
              <n-date-picker v-model:value="formValue.startTime" type="datetime" style="width: 100%" />
            </n-form-item>
            <n-form-item label="結束時間" path="endTime">
              <n-date-picker v-model:value="formValue.endTime" type="datetime" style="width: 100%" />
            </n-form-item>
            <n-form-item label="聯絡人" path="contactPerson">
              <n-input v-model:value="formValue.contactPerson" placeholder="請輸入聯絡人姓名" />
            </n-form-item>
            <n-form-item label="聯絡信箱" path="contactPhone">
              <n-input v-model:value="formValue.contactPhone" placeholder="請輸入聯絡信箱" />
            </n-form-item>
            <n-form-item label="現場安全" path="isSiteSafe">
              <n-switch v-model:value="formValue.isSiteSafe" />
            </n-form-item>
            <n-form-item label="安全注意事項" path="safetyNotes">
              <n-input v-model:value="formValue.safetyNotes" type="textarea" placeholder="請輸入安全注意事項" />
            </n-form-item>
            <div style="margin-left: 120px">
              <n-space>
                <n-button type="primary" @click="formSubmit">提交需求</n-button>
                <n-button @click="resetForm">重置</n-button>
                <n-button @click="fillWithDefaultData">預設</n-button>
              </n-space>
            </div>
          </n-form>
        </n-grid-item>
      </n-grid>
    </n-card>
  </div>
</template>

<script lang="ts" setup>
import { ref, reactive } from 'vue';
import { useMessage, NIcon } from 'naive-ui';
import { LocationOutline } from '@vicons/ionicons5';
import { useRouter } from 'vue-router'; // Import useRouter

const formRef = ref<any>(null);
const message = useMessage();
const router = useRouter(); // Initialize router

// Options for select inputs
const categoryOptions = [
  { label: '簡易修繕', value: 'SIMPLE_REPAIRS' },
  { label: '醫療協助', value: 'MEDICAL_ASSISTANCE' },
  { label: '物資發放', value: 'FOOD_DISTRIBUTION' },
  { label: '環境清理', value: 'ENVIRONMENTAL_CLEANUP' },
  { label: '其他', value: 'OTHER' },
];

const effortLevelOptions = [
  { label: '輕度', value: 'LIGHT' },
  { label: '中度', value: 'MEDIUM', },
  { label: '重度', value: 'HEAVY' },
];

const skillsOptions = [
  { label: '水電專業', value: 'PLUMBING_ELECTRICAL' },
  { label: '醫療急救', value: 'MEDICAL_FIRST_AID' },
  { label: '烹飪', value: 'COOKING' },
  { label: '駕駛', value: 'DRIVING' },
  { label: '溝通協調', value: 'COMMUNICATION' },
  { label: '建築', value: 'CONSTRUCTION' },
];

// Define the form's data structure
const defaultValueRef = () => ({
  title: '',
  description: '',
  address: '',
  category: null,
  peopleNeeded: 1,
  effortLevel: null,
  skills: [],
  startTime: null,
  endTime: null,
  contactPerson: '',
  contactPhone: '',
  isSiteSafe: false,
  safetyNotes: '',
});

const formValue = reactive(defaultValueRef());

// Define validation rules
const rules = {
  title: { required: true, message: '請輸入需求標題', trigger: 'blur' },
  description: { required: true, message: '請輸入需求描述', trigger: 'blur' },
  address: { required: true, message: '請輸入地址', trigger: 'blur' },
  category: { required: true, message: '請選擇需求類別', trigger: 'change' },
  peopleNeeded: { required: true, type: 'number', message: '請輸入所需人數', trigger: 'blur' },
  effortLevel: { required: true, message: '請選擇體能要求', trigger: 'change' },
  skills: { type: 'array', required: true, message: '請選擇所需技能', trigger: 'change' },
  startTime: { required: true, type: 'number', message: '請選擇開始時間', trigger: 'change' },
  endTime: { required: true, type: 'number', message: '請選擇結束時間', trigger: 'change' },
  contactPerson: { required: true, message: '請輸入聯絡人姓名', trigger: 'blur' },
  contactPhone: {
    required: true,
    message: '請輸入正確的聯絡信箱',
    trigger: 'blur',
    validator: (rule: any, value: string) => /^\S+@\S+\.\S+$/.test(value),
  },
  safetyNotes: { required: true, message: '請輸入安全注意事項', trigger: 'blur' },
};

// Default data for quick testing
function fillWithDefaultData() {
  const today = new Date();
  today.setHours(10, 0, 0, 0); // Set to 10:00:00 AM today

  const nextThursday = new Date();
  const dayOfWeek = nextThursday.getDay(); // 0 = Sunday, 1 = Monday, ..., 6 = Saturday
  const daysUntilThursday = (4 - dayOfWeek + 7) % 7; // Calculate days until next Thursday
  nextThursday.setDate(nextThursday.getDate() + daysUntilThursday);
  nextThursday.setHours(17, 0, 0, 0); // Set to 5:00:00 PM next Thursday

  const defaultData = {
    title: "社區中心屋頂漏水，急需簡易修繕",
    description: "因本次颱風影響，社區活動中心屋頂出現多處漏水，需要有基本防水處理經驗的志工協助。",
    address: "某市某區某里某鄰某街123號",
    category: "SIMPLE_REPAIRS",
    peopleNeeded: 3,
    effortLevel: "MEDIUM",
    skills: ["PLUMBING_ELECTRICAL"],
    startTime: today.getTime(), // Today at 10 AM
    endTime: nextThursday.getTime(), // Next Thursday at 5 PM
    contactPerson: "陳先生",
    contactPhone: "cecilc0988@gmail.com", // Updated email
    isSiteSafe: true,
    safetyNotes: "需要爬梯子，請注意安全"
  };
  Object.assign(formValue, defaultData);
  message.info('已帶入預設資料');
}

async function formSubmit() {
  formRef.value.validate(async (errors: any) => {
    if (!errors) {
      const apiPayload = {
        ...formValue,
        longitude: 0, // Hardcoded default value
        latitude: 0,  // Hardcoded default value
        // Format dates to ISO string without milliseconds and Z, then remove T and : for backend
        startTime: formValue.startTime ? new Date(formValue.startTime).toISOString().slice(0, 19) : '',
        endTime: formValue.endTime ? new Date(formValue.endTime).toISOString().slice(0, 19) : '',
        skills: formValue.skills,
      };

      message.loading('正在提交需求...');

      try {
        const response = await fetch('/aidlink-api/api/demands', { // Corrected API path
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
          },
          body: JSON.stringify(apiPayload),
        });

        const responseData = await response.json();

        if (response.ok) {
          message.success('需求提交成功！');
          console.log('API Response:', responseData);
          router.push('/public/mission-list'); // Redirect to mission list page
        } else {
          message.error(`需求提交失敗: ${responseData.message || '未知錯誤'}`);
          console.error('API Error Response:', responseData);
        }
      } catch (error) {
        message.error('網路請求失敗，請查看主控台。');
        console.error('Fetch Error:', error);
      }

    } else {
      message.error('驗證失敗，請檢查表單是否填寫完整');
    }
  });
}

function resetForm() {
  formRef.value.restoreValidation();
  formValue = Object.assign(formValue, defaultValueRef());
}
</script>
