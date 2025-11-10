<template>
  <n-flex vertical>
    <n-card :bordered="false">
      <BasicTable
        :columns="columns"
        :request="loadDataTable"
        :row-key="(row:ListData) => row.id"
        ref="actionRef"
        @update:checked-row-keys="onCheckedRow"
        :scroll-x="1090"
        :striped="true"
        :pagination="false"
      >
        <template #tableTitle>
          <n-space>
            <n-button type="primary" @click="addTable">
              <template #icon>
                <n-icon>
                  <PlusOutlined />
                </n-icon>
              </template>
              新增物資
            </n-button>
            <n-input
              v-model:value="searchTerm"
              placeholder="搜尋物品名稱"
              clearable
              style="width: 200px;"
              @update:value="handleSearch"
            />
          </n-space>
        </template>

        <template #toolbar> </template>
      </BasicTable>

      <n-modal v-model:show="showModal" :show-icon="false" preset="dialog" title="新增物資">
        <n-form
          :model="formParams"
          :rules="rules"
          ref="formRef"
          label-placement="left"
          :label-width="80"
          class="py-4"
        >
          <n-form-item label="物品名稱" path="itemName">
            <n-select
              v-model:value="formParams.itemName"
              placeholder="請選擇或輸入物品名稱"
              :options="itemNameOptions"
              filterable
              tag
              @update:value="handleItemNameSelect"
            />
          </n-form-item>
          <n-form-item label="類別" path="category">
            <n-select
              placeholder="請選擇類別"
              v-model:value="formParams.category"
              :options="[
                { label: '醫療用品', value: 'MEDICAL_SUPPLIES' },
                { label: '救災工具', value: 'DISASTER_TOOLS' },
              ]"
            />
          </n-form-item>
          <n-form-item label="單位" path="unit">
            <n-input placeholder="請輸入單位" v-model:value="formParams.unit" />
          </n-form-item>
          <n-form-item label="數量" path="quantity">
            <n-input-number placeholder="請輸入數量" v-model:value="formParams.quantity" />
          </n-form-item>
          <n-form-item label="警戒庫存" path="criticalStock">
            <n-input-number placeholder="請輸入警戒庫存" v-model:value="formParams.criticalStock" />
          </n-form-item>
          <n-form-item label="備註" path="notes">
            <n-input placeholder="請輸入備註" v-model:value="formParams.notes" type="textarea" :autosize="{ minRows: 2, maxRows: 5 }" />
          </n-form-item>
        </n-form>

        <template #action>
          <n-space>
            <n-button @click="() => (showModal = false)">取消</n-button>
            <n-button type="info" :loading="formBtnLoading" @click="confirmForm">確定</n-button>
          </n-space>
        </template>
      </n-modal>
    </n-card>
  </n-flex>
</template>

<script lang="ts" setup>
  import { reactive, ref, computed } from 'vue';
  import { BasicTable } from '@/components/Table';
  import { columns, ListData } from './columns';
  import { PlusOutlined } from '@vicons/antd';
  import { useRouter } from 'vue-router';
  import { type FormRules, useMessage } from 'naive-ui';
  import { useAuthStore } from '@/store/modules/auth'; // Import useAuthStore to get token

  const message = useMessage();

  const rules: FormRules = {
    itemName: {
      required: true,
      trigger: ['blur', 'input'],
      message: '請輸入物品名稱',
    },
    category: {
      required: true,
      trigger: ['change'],
      message: '請選擇類別',
    },
    unit: {
      required: true,
      trigger: ['blur', 'input'],
      message: '請輸入單位',
    },
    quantity: {
      type: 'number',
      required: true,
      trigger: ['blur', 'change'],
      message: '請輸入數量',
    },
    criticalStock: {
      type: 'number',
      required: true,
      trigger: ['blur', 'change'],
      message: '請輸入警戒庫存',
    },
    notes: {
      required: false,
      trigger: ['blur', 'input'],
      message: '請輸入備註',
    },
  };

  const router = useRouter();
  const formRef: any = ref(null);
  const actionRef = ref();
  const authStore = useAuthStore(); // Initialize auth store
  const inventoryList = ref<ListData[]>([]);
  const searchTerm = ref('');

  const itemNameOptions = computed(() =>
    inventoryList.value.map((item) => ({
      label: item.itemName,
      value: item.itemName,
      unit: item.unit,
    }))
  );

  function handleItemNameSelect(value, option) {
    if (option && option.unit) {
      formParams.unit = option.unit;
    }
  }

  function handleSearch() {
    reloadTable();
  }

  const showModal = ref(false);
  const formBtnLoading = ref(false);
  const formParams = reactive({
    itemName: '',
    category: null,
    unit: '',
    quantity: null,
    criticalStock: null,
    notes: '',
  });

  function addTable() {
    // Reset form fields when opening the modal
    formParams.itemName = '';
    formParams.category = null;
    formParams.unit = '';
    formParams.quantity = null;
    formParams.criticalStock = null;
    showModal.value = true;
  }

  const loadDataTable = async (res) => {
    try {
      const token = authStore.getToken; // Get token from store
      const headers: HeadersInit = {
        'Content-Type': 'application/json',
      };
      if (token) {
        headers['Authorization'] = `Bearer ${token}`; // Add Authorization header if token exists
      }

      const response = await fetch('/aidlink-api/api/inventory', {
        method: 'GET',
        headers: headers,
      });

      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`);
      }

      const data = await response.json();
      console.log('API Response for /api/inventory:', data);
      inventoryList.value = data; // Store the full inventory list

      let filteredData = data;
      if (searchTerm.value) {
        filteredData = data.filter(item =>
          item.itemName.toLowerCase().includes(searchTerm.value.toLowerCase())
        );
      }

      // BasicTable expects an object with list and total
      return {
        list: filteredData || [], // Assuming data is an array or can be used as list
        total: filteredData ? filteredData.length : 0, // Assuming total is the length of the array
      };
    } catch (error) {
      console.error('Error fetching inventory data:', error);
      return {
        list: [],
        total: 0,
      };
    }
  };

  function onCheckedRow(rowKeys) {
    console.log(rowKeys);
  }

  function reloadTable() {
    actionRef.value.reload();
  }

  async function confirmForm(e) {
    e.preventDefault();
    formBtnLoading.value = true;
    formRef.value.validate(async (errors) => {
      if (!errors) {
        try {
          const token = authStore.getToken;
          const headers: HeadersInit = {
            'Content-Type': 'application/json',
          };
          if (token) {
            headers['Authorization'] = `Bearer ${token}`;
          }

          const response = await fetch('/aidlink-api/api/inventory/add', {
            method: 'POST',
            headers: headers,
            body: JSON.stringify(formParams),
          });

          if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
          }

          message.success('新建成功');
          showModal.value = false;
          reloadTable();
        } catch (error) { 
          message.error(`新建失败: ${error.message}`);
        }
      } else {
        message.error('请填写完整信息');
      }
      formBtnLoading.value = false;
    });
  }
</script>

<style lang="less" scoped></style>
