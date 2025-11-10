import { RouteRecordRaw } from 'vue-router';
import { Layout } from '@/router/constant';
import { UserOutlined } from '@vicons/antd'; // 假设使用 UserOutlined 作为工作人员图标
import { renderIcon } from '@/utils/index';

const routes: Array<RouteRecordRaw> = [
  {
    path: '/worker',
    name: 'Worker',
    redirect: '/worker/list',
    component: Layout,
    meta: {
      title: '管理工作人員', // Manage Staff
      icon: renderIcon(UserOutlined), // 使用 UserOutlined 作为图标
      sort: 1, // 假设排序在 form (sort: 3) 之后
      alwaysShow: true,
      roles: ['ROLE_ADMIN'],
    },
    children: [
      {
        path: 'register-worker',
        name: 'worker-register-worker',
        meta: {
          title: '註冊工作人員', // Register Staff
        },
        component: () => import('@/views/worker/registerWorkerForm/RegisterWorkerForm.vue'),
      },
      {
        path: 'list',
        name: 'worker-list',
        meta: {
          title: '工作人員列表', // Staff List
        },
        component: () => import('@/views/worker/list/index.vue'),
      },
    ],
  },
];

export default routes;
