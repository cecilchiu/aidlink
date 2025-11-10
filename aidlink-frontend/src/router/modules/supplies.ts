import { RouteRecordRaw } from 'vue-router';
import { Layout } from '@/router/constant';
import { CubeOutline } from '@vicons/ionicons5';
import { renderIcon } from '@/utils/index';

const routes: Array<RouteRecordRaw> = [
  {
    path: '/supplies',
    name: 'Supplies',
    redirect: '/supplies/existing-supplies',
    component: Layout,
    meta: {
      title: '物資',
      icon: renderIcon(CubeOutline),
      sort: 2, // You might want to adjust the sort order later
      alwaysShow: true,
    },
    children: [
      {
        path: 'existing-supplies',
        name: 'existing-supplies',
        meta: {
          title: '現有物資',
        },
        component: () => import('@/views/supplies/existingSupplies/index.vue'),
      },
      {
        path: 'existing-supplies-info/:id?',
        name: 'existing-supplies-info',
        meta: {
          title: '現有物資詳情',
          hidden: true,
          activeMenu: 'existing-supplies',
        },
        component: () => import('@/views/supplies/existingSupplies/info.vue'),
      },
      {
        path: 'dispatch-supplies',
        name: 'dispatch-supplies',
        meta: {
          title: '發派物資',
        },
        component: () => import('@/views/supplies/dispatch-supplies/index.vue'),
      },
    ],
  },
];

export default routes;