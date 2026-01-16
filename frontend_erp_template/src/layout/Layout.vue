<script setup lang="ts">
import { SidebarProvider, SidebarInset } from '@/components/ui/sidebar'
import Sidebar from '@/layout/Sidebar.vue'
</script>

<template>
  <SidebarProvider>
    <Sidebar />
    <SidebarInset class="flex h-screen flex-col">
      <main class="flex-1 overflow-y-auto">
        <router-view />
      </main>
    </SidebarInset>
  </SidebarProvider>
</template>

<style scoped>

</style>
