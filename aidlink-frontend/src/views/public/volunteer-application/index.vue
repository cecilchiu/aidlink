<template>
  <div>
    <div class="n-layout-page-header">
      <n-card :bordered="false" title="成為志工">
        歡迎您加入我們的行列！請填寫以下資料，讓我們更認識您。
      </n-card>
    </div>
    <n-card :bordered="false" class="mt-4 proCard">
      <n-grid cols="1" responsive="screen">
        <n-grid-item>
          <n-form :label-width="120" :model="formValue" :rules="rules" label-placement="left" ref="formRef" class="py-8">
            <n-form-item label="姓名" path="name">
              <n-input v-model:value="formValue.name" placeholder="請輸入您的姓名" />
            </n-form-item>
            <n-form-item label="身分證字號" path="national_id_no">
              <n-input v-model:value="formValue.national_id_no" placeholder="請輸入您的身分證字號" />
            </n-form-item>
            <n-form-item label="生日" path="roc_birthday">
              <n-date-picker v-model:value="formValue.roc_birthday" type="date" style="width: 100%" />
            </n-form-item>
            <n-form-item label="手機" path="contact_phone">
              <n-input-group>
                <n-input v-model:value="formValue.contact_phone" placeholder="09開頭，共10碼" :style="{ width: '70%' }" />
                <n-button type="primary" @click="handleSendCodeClick" :disabled="isPhoneVerified || isSendingCode || phoneCooldown > 0" :style="{ width: '30%' }">
                  {{ isPhoneVerified ? '已驗證' : (phoneCooldown > 0 ? `${phoneCooldown}s` : '驗證') }}
                </n-button>
              </n-input-group>
              <n-icon v-if="isPhoneVerified" color="#18a058" style="margin-left: 8px;"><CheckmarkCircle /></n-icon>
            </n-form-item>
            <n-form-item label="Email" path="email">
              <n-input-group>
                <n-input v-model:value="formValue.email" placeholder="請輸入您的Email" :style="{ width: '70%' }" />
                <n-button type="primary" @click="handleSendEmailCodeClick" :disabled="isEmailVerified || isSendingEmailCode || emailCooldown > 0" :style="{ width: '30%' }">
                  {{ isEmailVerified ? '已驗證' : (emailCooldown > 0 ? `${emailCooldown}s` : '驗證') }}
                </n-button>
              </n-input-group>
              <n-icon v-if="isEmailVerified" color="#18a058" style="margin-left: 8px;"><CheckmarkCircle /></n-icon>
            </n-form-item>
            <n-form-item label="居住地址" path="registered_address">
              <n-input v-model:value="formValue.registered_address" placeholder="請輸入您的居住地址" />
            </n-form-item>
            <n-form-item label="血型" path="blood_type">
              <n-select v-model:value="formValue.blood_type" :options="bloodTypeOptions" placeholder="請選擇血型" />
            </n-form-item>
            <n-form-item label="體能評估" path="effort_level">
              <n-select v-model:value="formValue.effort_level" :options="effortLevelOptions" placeholder="請評估您的體能狀況" />
            </n-form-item>
            <n-form-item label="專業證照" path="professional_license">
              <n-select v-model:value="formValue.professional_license" :options="professionalLicenseOptions" multiple placeholder="可多選" />
            </n-form-item>
            <n-form-item label="駕照類型" path="driver_license">
              <n-select v-model:value="formValue.driver_license" :options="driverLicenseOptions" multiple placeholder="可多選" />
            </n-form-item>
            <n-form-item label="語言" path="language">
              <n-select v-model:value="formValue.language" :options="languageOptions" multiple placeholder="可多選" />
            </n-form-item>
            <n-form-item label="特殊技能" path="special_skill">
              <n-input v-model:value="formValue.special_skill" type="textarea" placeholder="請描述您的特殊技能，例如：野外生存" />
            </n-form-item>
            <n-form-item label="緊急聯絡人" path="emergency_contact">
              <n-input v-model:value="formValue.emergency_contact" placeholder="請輸入緊急聯絡人姓名" />
            </n-form-item>
            <n-form-item label="緊急聯絡人電話" path="emergency_contact_phone">
              <n-input v-model:value="formValue.emergency_contact_phone" placeholder="09開頭，共10碼" />
            </n-form-item>
            <div style="margin-left: 120px">
              <n-space>
                <n-button type="primary" @click="formSubmit" :disabled="!isPhoneVerified || !isEmailVerified">提交申請</n-button>
                <n-button @click="resetForm">重置</n-button>
                <n-button @click="fillWithDefaultData">預設</n-button>
              </n-space>
            </div>
          </n-form>
        </n-grid-item>
      </n-grid>
    </n-card>
  </div>
  <QrCodeModal v-model:show="showModal" :qrCode="qrCodeData" :deepLink="deepLinkData" />

  <!-- Phone Verification Modal -->
  <n-modal v-model:show="showVerificationModal" preset="dialog" title="請輸入手機驗證碼" :mask-closable="false" style="width: 400px;">
    <n-card :bordered="false" role="dialog" aria-modal="true">
      <n-space vertical align="center">
        <div style="margin-bottom: 10px; font-size: 16px;">驗證碼將在 <span style="color: red; font-weight: bold;">{{ phoneTimerDisplay }}</span> 後過期</div>
        <div style="margin-bottom: 10px; font-size: 14px;">剩餘次數: {{ 3 - phoneRetryCount }}</div>
        <n-space justify="center" :size="[2, 0]" class="no-wrap-space" style="flex-wrap: nowrap;">
          <n-input
            v-for="(digit, index) in codeDigits"
            :key="index"
            :ref="(el) => { if (el) codeInputsRef[index] = el; }"
            v-model:value="codeDigits[index]"
            type="text"
            maxlength="1"
            placeholder=""
            @input="(value) => handleCodeInput(index, value as string)"
            @keydown="(event) => handleCodeKeydown(index, event)"
            :autofocus="index === 0"
            style="width: 40px; height: 40px; text-align: center; font-size: 24px; border-radius: 4px;"
          />
        </n-space>
      </n-space>
    </n-card>
  </n-modal>

  <!-- Email Verification Modal -->
  <n-modal v-model:show="showEmailVerificationModal" preset="dialog" title="請輸入Email驗證碼" :mask-closable="false" style="width: 400px;">
    <n-card :bordered="false" role="dialog" aria-modal="true">
      <n-space vertical align="center">
        <div style="margin-bottom: 10px; font-size: 16px;">驗證碼將在 <span style="color: red; font-weight: bold;">{{ emailTimerDisplay }}</span> 後過期</div>
        <div style="margin-bottom: 10px; font-size: 14px;">剩餘次數: {{ 3 - emailRetryCount }}</div>
        <n-space justify="center" :size="[8, 0]">
          <n-input
            v-for="(digit, index) in emailCodeDigits"
            :key="index"
            :ref="(el) => { if (el) emailCodeInputsRef[index] = el; }"
            v-model:value="emailCodeDigits[index]"
            type="text"
            maxlength="1"
            placeholder=""
            @input="(value) => handleEmailCodeInput(index, value as string)"
            @keydown="(event) => handleEmailCodeKeydown(index, event)"
            style="width: 40px; height: 40px; text-align: center; font-size: 24px; border-radius: 4px;"
            :autofocus="index === 0"
            :input-props="{ inputmode: 'numeric', pattern: '[0-9]*' }"
          />
        </n-space>
      </n-space>
    </n-card>
  </n-modal>
</template>

<script lang="ts" setup>
import { ref, reactive, watch, nextTick, computed } from 'vue';
import { useMessage, NInput, NButton, NModal, NSpace, NForm, NFormItem, NDatePicker, NSelect, NCard, NIcon, NInputGroup } from 'naive-ui';
import QrCodeModal from '@/components/Custom/QrCodeModal.vue';
import { CheckmarkCircle } from '@vicons/ionicons5';

const showModal = ref(false);
const qrCodeData = ref('');
const deepLinkData = ref('');

const formRef = ref<any>(null);
const message = useMessage();

// --- Phone Verification State ---
const showVerificationModal = ref(false);
const codeDigits = reactive(Array(6).fill(''));
const codeInputsRef = ref([]);
const isPhoneVerified = ref(false);
const isSendingCode = ref(false);
const phoneTimer = ref(300);
let phoneTimerId: number | null = null;
const phoneRetryCount = ref(0);
const phoneCooldown = ref(0);
let phoneCooldownTimerId: number | null = null;

// --- Email Verification State ---
const showEmailVerificationModal = ref(false);
const emailCodeDigits = reactive(Array(4).fill(''));
const emailCodeInputsRef = ref([]);
const isEmailVerified = ref(false);
const isSendingEmailCode = ref(false);
const emailTimer = ref(300);
let emailTimerId: number | null = null;
const emailRetryCount = ref(0);
const emailCooldown = ref(0);
let emailCooldownTimerId: number | null = null;

const phoneTimerDisplay = computed(() => {
  const minutes = Math.floor(phoneTimer.value / 60).toString().padStart(2, '0');
  const seconds = (phoneTimer.value % 60).toString().padStart(2, '0');
  return `${minutes}:${seconds}`;
});

const emailTimerDisplay = computed(() => {
  const minutes = Math.floor(emailTimer.value / 60).toString().padStart(2, '0');
  const seconds = (emailTimer.value % 60).toString().padStart(2, '0');
  return `${minutes}:${seconds}`;
});

// Watch for phone modal open to focus the first input
watch(showVerificationModal, (newValue) => {
  if (newValue) {
    phoneRetryCount.value = 0;
    nextTick(() => {
      if (codeInputsRef.value[0] && (codeInputsRef.value[0] as any).focus) {
        (codeInputsRef.value[0] as any).focus();
      }
    });
    phoneTimer.value = 300;
    phoneTimerId = window.setInterval(() => {
      phoneTimer.value--;
      if (phoneTimer.value <= 0) {
        if (phoneTimerId) clearInterval(phoneTimerId);
        message.error('驗證碼已過期');
        showVerificationModal.value = false;
      }
    }, 1000);
  } else {
    codeDigits.fill('');
    if (phoneTimerId) clearInterval(phoneTimerId);
  }
});

// Watch for email modal open to focus the first input
watch(showEmailVerificationModal, (newValue) => {
  if (newValue) {
    emailRetryCount.value = 0;
    nextTick(() => {
      if (emailCodeInputsRef.value[0] && (emailCodeInputsRef.value[0] as any).focus) {
        (emailCodeInputsRef.value[0] as any).focus();
      }
    });
    emailTimer.value = 300;
    emailTimerId = window.setInterval(() => {
      emailTimer.value--;
      if (emailTimer.value <= 0) {
        if (emailTimerId) clearInterval(emailTimerId);
        message.error('驗證碼已過期');
        showEmailVerificationModal.value = false;
      }
    }, 1000);
  } else {
    emailCodeDigits.fill('');
    if (emailTimerId) clearInterval(emailTimerId);
  }
});

// Handle input for each phone digit
const handleCodeInput = (index: number, value: string) => {
  if (value.length > 1) codeDigits[index] = value.charAt(0);
  else codeDigits[index] = value;

  if (codeDigits[index] !== '' && index < 5) {
    (codeInputsRef.value[index + 1] as any)?.focus();
  }

  if (codeDigits.every(digit => digit !== '')) {
    handleVerifyCode();
  }
};

// Handle keydown for phone backspace navigation
const handleCodeKeydown = (index: number, event: KeyboardEvent) => {
  if (event.key === 'Backspace' && codeDigits[index] === '' && index > 0) {
    (codeInputsRef.value[index - 1] as any)?.focus();
  }
};

// Handle input for each email digit
const handleEmailCodeInput = (index: number, value: string) => {
  if (value.length > 1) emailCodeDigits[index] = value.charAt(0);
  else emailCodeDigits[index] = value;

  if (emailCodeDigits[index] !== '' && index < 3) {
    (emailCodeInputsRef.value[index + 1] as any)?.focus();
  }

  if (emailCodeDigits.every(digit => digit !== '')) {
    handleVerifyEmailCode();
  }
};

// Handle keydown for email backspace navigation
const handleEmailCodeKeydown = (index: number, event: KeyboardEvent) => {
  if (event.key === 'Backspace' && emailCodeDigits[index] === '' && index > 0) {
    (emailCodeInputsRef.value[index - 1] as any)?.focus();
  }
};

// Define options for select inputs
const bloodTypeOptions = [
  { label: 'A', value: 'A' },
  { label: 'B', value: 'B' },
  { label: 'AB', value: 'AB' },
  { label: 'O', value: 'O' },
];

const professionalLicenseOptions = [
  { label: '醫療專業', value: '1' },
  { label: '水電專業', value: '2' },
  { label: '建築專業', value: '3' },
];

const driverLicenseOptions = [
  { label: '普通小型車', value: '1' },
  { label: '普通重型機車', value: '2' },
  { label: '大型重型機車', value: '3' },
  { label: '普通大貨車', value: '4' },
  { label: '普通大客車', value: '5' },
  { label: '職業聯結車', value: '6' },
];

const effortLevelOptions = [
  { label: '輕度', value: 'LIGHT' },
  { label: '中度', value: 'MEDIUM' },
  { label: '重度', value: 'HEAVY' },
];

const languageOptions = [
  { label: '國語', value: '1' },
  { label: '台灣閩南語', value: '2' },
  { label: '客家語', value: '3' },
  { label: '台灣原住民語', value: '4' },
  { label: '英語', value: '5' },
  { label: '日語', value: '6' },
];

// Define the form's data structure
const defaultValueRef = () => ({
  name: '',
  roc_birthday: null,
  registered_address: '',
  contact_phone: '',
  email: '',
  blood_type: null,
  national_id_no: '',
  professional_license: [],
  driver_license: [],
  special_skill: '',
  effort_level: null,
  language: [],
  emergency_contact: '',
  emergency_contact_phone: '',
});

let formValue = reactive(defaultValueRef());

// Reset verification status if phone number changes
watch(() => formValue.contact_phone, () => {
  if (isPhoneVerified.value) {
    isPhoneVerified.value = false;
    message.warning('手機號碼已變更，請重新驗證');
  }
});

// Reset verification status if email changes
watch(() => formValue.email, () => {
  if (isEmailVerified.value) {
    isEmailVerified.value = false;
    message.warning('Email已變更，請重新驗證');
  }
});

// Define validation rules
const rules = {
  name: { required: true, message: '請輸入姓名', trigger: 'blur' },
  roc_birthday: { required: true, type: 'number', message: '請選擇出生年月日', trigger: 'change' },
  registered_address: { required: true, message: '請輸入居住地址', trigger: 'blur' },
  contact_phone: [
    {
      required: true,
      message: '手機號碼為必填',
    },
    {
      pattern: /^09\d{8}$/,
      message: '請輸入正確的手機號碼 (09開頭，共10碼)',
      trigger: ['input', 'blur'],
    },
  ],
  email: [
    {
      required: true,
      message: 'Email為必填',
    },
    {
      type: 'email',
      message: '請輸入有效的Email地址',
      trigger: ['input', 'blur'],
    },
  ],
  national_id_no: { required: true, message: '請輸入身分證字號', trigger: 'blur' },
  emergency_contact: { required: true, message: '請輸入緊急聯絡人', trigger: 'blur' },
  emergency_contact_phone: [
    {
      required: true,
      message: '緊急聯絡人電話為必填',
    },
    {
      pattern: /^09\d{8}$/,
      message: '請輸入正確的手機號碼 (09開頭，共10碼)',
      trigger: ['input', 'blur'],
    },
  ],
};

async function handleSendCodeClick() {
  const phone = formValue.contact_phone;
  const isPhoneValid = phone && /^09\d{8}$/.test(phone);

  if (isPhoneValid) {
    // Validation passed
    isSendingCode.value = true;
    phoneCooldown.value = 60;
    phoneCooldownTimerId = window.setInterval(() => {
      phoneCooldown.value--;
      if (phoneCooldown.value <= 0) {
        if (phoneCooldownTimerId) clearInterval(phoneCooldownTimerId);
      }
    }, 1000);
    message.loading('正在發送驗證碼...', { duration: 1500 });
    setTimeout(() => {
      isSendingCode.value = false;
      showVerificationModal.value = true;
      codeDigits.fill('');
    }, 1500);
  } else {
    // Validation failed - manually trigger display and show a fallback message
    formRef.value.validate(undefined, (rule: any) => rule?.path === 'contact_phone');
    message.error('請輸入有效的手機號碼');
  }
}

async function handleSendEmailCodeClick() {
  const { name, email } = formValue;
  const isNameValid = name && name.length > 0;
  const isEmailValid = email && /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email);

  if (isNameValid && isEmailValid) {
    isSendingEmailCode.value = true;
    emailCooldown.value = 60;
    emailCooldownTimerId = window.setInterval(() => {
      emailCooldown.value--;
      if (emailCooldown.value <= 0) {
        if (emailCooldownTimerId) clearInterval(emailCooldownTimerId);
      }
    }, 1000);
    const loadingMessage = message.loading('正在發送Email驗證碼...', { duration: 0 });

    try {
      const params = new URLSearchParams({ name, email });
      const response = await fetch(`/aidlink-api/message/send-mail-code?${params.toString()}`);

      loadingMessage.destroy();

      if (response.ok) {
        message.success('驗證碼已發送，請檢查您的Email');
        showEmailVerificationModal.value = true;
        emailCodeDigits.fill('');
      } else {
        const errorData = await response.json().catch(() => ({}));
        message.error(`發送失敗: ${errorData.message || response.statusText}`);
      }
    } catch (error) {
      loadingMessage.destroy();
      message.error('網路請求失敗，請稍後再試');
    } finally {
      isSendingEmailCode.value = false;
    }
  } else {
    if (!isNameValid) {
      formRef.value.validate(undefined, (rule: any) => rule.path === 'name');
    }
    if (!isEmailValid) {
      formRef.value.validate(undefined, (rule: any) => rule.path === 'email');
    }
    message.error('請先輸入有效的姓名和Email');
  }
}

function handleVerifyCode() {
  const enteredCode = codeDigits.join('');
  if (enteredCode === '000000') {
    message.success('手機驗證成功！');
    isPhoneVerified.value = true;
    showVerificationModal.value = false;
  } else {
    phoneRetryCount.value++;
    if (phoneRetryCount.value >= 3) {
      message.error('驗證失敗次數過多，請稍後再試');
      showVerificationModal.value = false;
    } else {
      message.error('驗證碼錯誤，請重新輸入');
    }
  }
}

async function handleVerifyEmailCode() {
  const code = emailCodeDigits.join('');
  const { email } = formValue;

  if (code.length !== 4) return;

  try {
    const params = new URLSearchParams({ email, code });
    const response = await fetch(`/aidlink-api/message/validate-mail-code?${params.toString()}`);

    if (response.ok) {
      const result = await response.text();
      if (result === 'true') {
        message.success('Email 驗證成功！');
        isEmailVerified.value = true;
        showEmailVerificationModal.value = false;
      } else {
        emailRetryCount.value++;
        if (emailRetryCount.value >= 3) {
          message.error('驗證失敗次數過多，請稍後再試');
          showEmailVerificationModal.value = false;
        } else {
          message.error('驗證碼錯誤，請重新輸入');
          emailCodeDigits.fill('');
          if (emailCodeInputsRef.value[0] && (emailCodeInputsRef.value[0] as any).focus) {
            (emailCodeInputsRef.value[0] as any).focus();
          }
        }
      }
    } else {
      const errorData = await response.json().catch(() => ({}));
      message.error(`驗證失敗: ${errorData.message || response.statusText}`);
      emailCodeDigits.fill('');
    }
  } catch (error) {
    message.error('網路請求失敗，請稍後再試');
    emailCodeDigits.fill('');
  }
}

async function formSubmit() {
  formRef.value.validate(async (errors: any) => {
    if (!errors) {
      const apiPayload = {
        ...formValue,
        roc_birthday: formValue.roc_birthday ? new Date(formValue.roc_birthday).toISOString().split('T')[0].replace(/-/g, '') : '',
        professional_license: formValue.professional_license.join(','),
        driver_license: formValue.driver_license.join(','),
        language: formValue.language.join(','),
      };

      message.loading('正在提交申請...');

      try {
        const response = await fetch('/aidlink-api/api/qrcode/data', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
          },
          body: JSON.stringify(apiPayload),
        });

        const responseData = await response.json();

        if (response.ok) {
          message.success('API 請求成功！');
          qrCodeData.value = responseData.qrCode;
          deepLinkData.value = responseData.deepLink;
          showModal.value = true;
        } else {
          message.error(`API 請求失敗: ${responseData.message || '未知錯誤'}`);
        }
      } catch (error) {
        message.error('網路請求失敗，請查看主控台。');
      }

    } else {
      message.error('驗證失敗，請檢查表單是否填寫完整');
    }
  });
}

function resetForm() {
  formRef.value.restoreValidation();
  Object.assign(formValue, defaultValueRef());
  isPhoneVerified.value = false;
  isEmailVerified.value = false;
}

function fillWithDefaultData() {
  const defaultData = {
    name: "tokki",
    roc_birthday: new Date('2022-11-27').getTime(),
    registered_address: "貓屋",
    contact_phone: "0912345678",
    email: "cecilc0988@gmail.com",
    blood_type: "A",
    national_id_no: "G122345678",
    professional_license: ["1"],
    driver_license: ["1"],
    special_skill: "無",
    effort_level: "LIGHT",
    language: ["1"],
    emergency_contact: "我的主人",
    emergency_contact_phone: "0912345678"
  };
  Object.assign(formValue, defaultData);
  message.info('已帶入預設資料');
}
</script>