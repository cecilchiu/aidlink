<template>
  <div class="public-layout-header">
    <div class="logo">
      <img :src="websiteConfig.logo" alt="Logo" />
      <h2 class="title">{{ websiteConfig.title }}</h2>
    </div>
    <n-popover trigger="click" placement="bottom-end" :show-arrow="false" v-model:show="showPopover">
      <template #trigger>
        <div class="hamburger-menu">
          <n-button text style="font-size: 24px">
            <n-icon><MenuOutline /></n-icon>
          </n-button>
        </div>
      </template>
      <div class="popover-navigation-links">
        <router-link to="/public/mission-list" @click="showPopover = false">
          <n-button text block>任務列表</n-button>
        </router-link>
        <router-link to="/public/volunteer-application" @click="showPopover = false">
          <n-button text block>成為志工</n-button>
        </router-link>
        <router-link to="/public/demand-creation" @click="showPopover = false">
          <n-button text block>建立人力需求</n-button>
        </router-link>
        <router-link to="/public/current-mission-query" @click="showPopover = false">
          <n-button text block>查詢當前任務</n-button>
        </router-link>
      </div>
    </n-popover>
  </div>
</template>

<script lang="ts" setup>
import { ref } from 'vue';
import { websiteConfig } from '@/config/website.config';
import { NButton, NIcon, NPopover } from 'naive-ui';
import { MenuOutline } from '@vicons/ionicons5';

const showPopover = ref(false);
</script>

<style lang="less" scoped>
.public-layout-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  height: 64px;
  box-shadow: 0 1px 4px rgb(0 21 41 / 8%);
}

.logo {
  display: flex;
  align-items: center;
  
  img {
    height: 32px;
    margin-right: 10px;
  }

  .title {
    margin: 0;
    font-size: 18px;
    font-weight: bold;
  }
}

.hamburger-menu {
  display: flex;
  align-items: center;
}

.popover-navigation-links {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 10px 0;
}
</style>
