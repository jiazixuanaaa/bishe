<template>
  <AppLayout
    sidebar-bg="#21262d"
    logo-text="系统管理"
    collapse-icon="Setting"
    route-name="Admin"
    dashboard-path="/admin/dashboard"
    user-name-field="adminName"
    default-user-name="管理员"
  />
</template>

<script setup>
import AppLayout from './AppLayout.vue'
</script>
