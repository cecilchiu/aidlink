import { RouteRecordRaw } from 'vue-router';
import { Layout } from '@/router/constant';
import { ListOutline } from '@vicons/ionicons5'; // Using ListOutline as an example icon
import { renderIcon } from '@/utils/index';

const routes: Array<RouteRecordRaw> = [
  {
    path: '/mission',
    name: 'Mission',
    redirect: '/mission/current-mission',
    component: Layout,
    meta: {
      title: '任務', // Missions
      icon: renderIcon(ListOutline), // Using ListOutline as an example icon
      sort: 5, // Assign a suitable sort order, assuming it comes after 'worker' (sort: 4)
      alwaysShow: true, // Ensure it appears as a parent menu item
    },
    children: [
      {
        path: 'current-mission',
        name: 'CurrentMission',
        meta: {
          title: '當前任務', // Current Missions
        },
        component: () => import('@/views/mission/current-mission/index.vue'),
      },
      {
        path: 'dispatch-mission',
        name: 'DispatchMission',
        meta: {
          title: '發派任務', // Dispatch Mission
        },
        component: () => import('@/views/mission/dispatch-mission/index.vue'),
      },
      {
        path: 'sign-out-mission',
        name: 'SignOutMission',
        meta: {
          title: '簽退任務',
        },
        component: () => import('@/views/mission/sign-out-mission/index.vue'),
      },
    ],
  },
];

export default routes;
