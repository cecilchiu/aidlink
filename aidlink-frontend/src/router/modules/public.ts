import { RouteRecordRaw } from 'vue-router';
import { GlobeOutline } from '@vicons/ionicons5';
import { renderIcon } from '@/utils/index';

const routes: Array<RouteRecordRaw> = [
  {
    path: '/public',
    name: 'Public',
    component: () => import('@/layout/PublicLayout.vue'),
    redirect: '/public/mission-list',
    meta: {
      title: '公開功能',
      ignoreAuth: true,
      icon: renderIcon(GlobeOutline),
    },
    children: [
      {
        path: 'mission-list',
        name: 'PublicMissionList',
        meta: {
          title: '任務列表',
          ignoreAuth: true,
        },
        component: () => import('@/views/public/mission-list/index.vue'),
      },
      {
        path: 'volunteer-application',
        name: 'PublicVolunteerApplication',
        meta: {
          title: '成為志工',
          ignoreAuth: true,
        },
        component: () => import('@/views/public/volunteer-application/index.vue'),
      },
      {
        path: 'demand-creation',
        name: 'PublicDemandCreation',
        meta: {
          title: '建立人力需求',
          ignoreAuth: true,
        },
        component: () => import('@/views/public/demand-creation/index.vue'),
      },
      {
        path: 'current-mission-query',
        name: 'PublicCurrentMissionQuery',
        meta: {
          title: '查詢當前任務',
          ignoreAuth: true,
        },
        component: () => import('@/views/public/current-mission-query/index.vue'),
      },
    ],
  },
];

export default routes;