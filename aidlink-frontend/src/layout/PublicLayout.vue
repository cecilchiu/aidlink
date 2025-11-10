<template>
  <div>
    <PublicPageHeader />
    <main>
      <router-view />
    </main>
  </div>
</template>

<script lang="ts" setup>
import PublicPageHeader from './components/Header/PublicPageHeader.vue';
</script>