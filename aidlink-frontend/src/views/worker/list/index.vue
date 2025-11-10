<template>
  <div>
    <div class="n-layout-page-header">
      <n-card :bordered="false" title="工作人員列表">
        管理系統中的所有工作人員。
      </n-card>
    </div>
    <n-card :bordered="false" class="mt-4 proCard">
            <BasicForm @register="register" @submit="handleSubmit" @reset="handleReset" submitButtonText="查詢" resetButtonText="重置" />
      <BasicTable
        :columns="columns"
        :request="loadDataTable"
        :row-key="(row) => row.id"
        ref="actionRef"
        :actionColumn="actionColumn"
        @update:checked-row-keys="onCheckedRow"
        :scroll-x="1000"
        :pagination="false"
      >
      </BasicTable>
    </n-card>
  </div>
</template>

<script lang="ts" setup>
  import { h, reactive, ref } from 'vue';
  import { NButton, NPopconfirm, NSpace, NTag, NSelect, NIcon, NDropdown } from 'naive-ui';
  import { BasicTable, BasicColumn, useTable } from '@/components/Table';
  import { BasicForm, useForm } from '@/components/Form';
  import { PlusOutlined } from '@vicons/antd';
  import { useRouter } from 'vue-router';
  import { PageEnum } from '@/enums/pageEnum';
  import { useMessage } from 'naive-ui';

  const router = useRouter();
  const message = useMessage();
  const actionRef = ref();

  const columns: BasicColumn[] = [
    {
      title: 'ID',
      key: 'id',
      width: 80,
    },
    {
      title: '姓名',
      key: 'name',
      width: 150,
    },
    {
      title: '聯絡電話',
      key: 'contactPhone',
      width: 150,
    },
    {
      title: '狀態',
      key: 'status',
      width: 100,
      render(row) {
        const status = row.status;
        const type = status === 'ACTIVE' ? 'success' : 'error';
        const label = status === 'ACTIVE' ? '啟用' : '停用';
        return h(NTag, { type }, { default: () => label });
      },
    },
  ];

  const actionColumn: BasicColumn = {
    width: 100,
    title: '操作',
    key: 'action',
    fixed: 'right',
    render(row) {
      const statusOptions = [
        { label: '啟用', key: 'ACTIVE' },
        { label: '停用', key: 'INACTIVE' },
      ];
      return h(NSpace, {}, {
        default: () => [
          h(NDropdown, {
            trigger: 'click',
            options: statusOptions,
            onSelect: (key) => handleStatusToggle(row.id, key),
          }, {
            default: () => h(NButton, {
              type: 'info',
              size: 'small',
            }, { default: () => '編輯狀態' }),
          }),
          h(NPopconfirm, {
            onPositiveClick: () => handleDelete(row),
            placement: 'left',
            trigger: 'click',
          }, {
            trigger: () => h(NButton, {
              type: 'error',
              size: 'small',
            }, { default: () => '刪除' }),
            default: () => '確定刪除嗎？',
          }),
        ],
      });
    },
  };

  async function handleStatusToggle(workerId: number, newStatus: string) {
    const token = localStorage.getItem('accessToken');
    if (!token) {
      message.error('無法獲取登入資訊，請重新登入。');
      router.push(PageEnum.BASE_LOGIN);
      return;
    }

    try {
      const response = await fetch(`/aidlink-api/api/workers/${workerId}/status`, {
        method: 'PUT',
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ status: newStatus }),
      });

      if (!response.ok) {
        if (response.status === 401) {
          message.error('登入已逾時，將為您跳轉到登入頁面。');
          setTimeout(() => {
            router.push(PageEnum.BASE_LOGIN);
          }, 1500);
          return;
        }
        throw new Error(`API 請求失敗，狀態碼：${response.status}`);
      }

      message.success('工作人員狀態更新成功！');
      actionRef.value.reload(); // Reload table to reflect changes
    } catch (error) {
      console.error('更新工作人員狀態失敗:', error);
      message.error(`更新工作人員狀態失敗：${error.message}`);
    }
  }

      const [register, { getFieldsValue }] = useForm({    gridProps: { cols: '1 s:1 m:2 l:3 xl:4 2xl:4' },
    labelWidth: 80,
    schemas: [
      {
        field: 'name',
        label: '姓名',
        component: 'NInput',
        componentProps: {
          placeholder: '請輸入姓名',
        },
      },
      {
        field: 'contactPhone',
        label: '聯絡電話',
        component: 'NInput',
        componentProps: {
          placeholder: '請輸入聯絡電話',
        },
      },
    ],
  });

  const loadDataTable = async (res) => {
    const currentPage = res.page !== undefined ? res.page - 1 : 0; // Default to 0 if not provided
    const currentSize = res.pageSize !== undefined ? res.pageSize : 10; // Default to 10 if not provided

    const params = {
      page: currentPage,
      size: currentSize,
      searchKeyword: getFieldsValue().name || getFieldsValue().contactPhone || undefined,
    };

    const token = localStorage.getItem('accessToken');
    if (!token) {
      message.error('無法獲取登入資訊，請重新登入。');
      router.push(PageEnum.BASE_LOGIN);
      return { list: [], page: 1, pageCount: 0, total: 0 };
    }

    try {
      const queryParams = new URLSearchParams();
      if (params.searchKeyword) {
        queryParams.append('searchKeyword', params.searchKeyword);
      }
      queryParams.append('page', params.page.toString());
      queryParams.append('size', params.size.toString());

      const response = await fetch(`/aidlink-api/api/workers/list?${queryParams.toString()}`, {
        method: 'GET',
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json',
        },
      });

      if (!response.ok) {
        if (response.status === 401) {
          message.error('登入已逾時，將為您跳轉到登入頁面。');
          setTimeout(() => {
            router.push(PageEnum.BASE_LOGIN);
          }, 1500);
          return { list: [], page: 1, pageCount: 0, total: 0 };
        }
        throw new Error(`API 請求失敗，狀態碼：${response.status}`);
      }

      const data = await response.json();
      return data;
    } catch (error) {
      console.error('獲取工作人員列表失敗:', error);
      message.error(`獲取工作人員列表失敗：${error.message}`);
      return { list: [], page: 1, pageCount: 0, total: 0 };
    }
  };

  function onCheckedRow(rowKeys) {
    console.log(rowKeys);
  }

  function handleSubmit(values: Recordable) {
    console.log(values);
    actionRef.value.reload();
  }

  function handleReset(values: Recordable) {
    console.log(values);
    actionRef.value.reload();
  }

  async function handleDelete(row) {
    const token = localStorage.getItem('accessToken');
    if (!token) {
      message.error('無法獲取登入資訊，請重新登入。');
      router.push(PageEnum.BASE_LOGIN);
      return;
    }

    try {
      const response = await fetch(`/aidlink-api/api/workers/${row.id}`, {
        method: 'DELETE',
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json',
        },
      });

      if (!response.ok) {
        if (response.status === 401) {
          message.error('登入已逾時，將為您跳轉到登入頁面。');
          setTimeout(() => {
            router.push(PageEnum.BASE_LOGIN);
          }, 1500);
          return;
        }
        throw new Error(`API 請求失敗，狀態碼：${response.status}`);
      }

      message.success(`工作人員 ${row.name} 已成功刪除！`);
      actionRef.value.reload(); // Reload table to reflect changes
    } catch (error) {
      console.error('刪除工作人員失敗:', error);
      message.error(`刪除工作人員失敗：${error.message}`);
    }
  }
</script>

<style lang="less" scoped></style>
