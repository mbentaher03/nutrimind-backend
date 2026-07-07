<template>
  <div class="min-h-screen bg-slate-50 font-sans text-slate-900">
    <nav v-if="authStore.isAuthenticated" class="bg-white shadow-sm border-b border-slate-200 sticky top-0 z-10">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="flex justify-between h-16">
          <div class="flex items-center">
            <span class="text-xl font-bold bg-clip-text text-transparent bg-gradient-to-r from-emerald-500 to-teal-600">
              NutriMind AI
            </span>
          </div>
          <div class="flex items-center space-x-4">
            <router-link to="/dashboard" class="text-slate-600 hover:text-emerald-600 px-3 py-2 rounded-md font-medium transition-colors">Dashboard</router-link>
            <router-link to="/analysis" class="text-slate-600 hover:text-emerald-600 px-3 py-2 rounded-md font-medium transition-colors">AI Analysis</router-link>
            <div class="h-6 w-px bg-slate-200 mx-2"></div>
            <span class="text-sm text-slate-500 font-medium">Hi, {{ authStore.user?.username }}</span>
            <button @click="handleLogout" class="ml-4 text-sm font-medium text-rose-600 hover:text-rose-800 transition-colors">Logout</button>
          </div>
        </div>
      </div>
    </nav>

    <!-- Global Notification Banner for STOMP WebSocket -->
    <div v-if="notification" class="bg-gradient-to-r from-rose-500 to-orange-500 text-white px-4 py-3 shadow-md transform transition-all duration-500 flex justify-between items-center z-50 fixed w-full top-0 md:top-16">
      <div class="flex items-center">
        <svg class="w-6 h-6 mr-3 flex-shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>
        <span class="font-medium text-sm md:text-base">{{ notification }}</span>
      </div>
      <button @click="notification = null" class="text-white hover:text-orange-200 transition-colors p-1">
        <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path></svg>
      </button>
    </div>

    <main class="w-full">
      <router-view v-if="!authStore.loading" />
      <div v-else class="flex justify-center items-center h-[80vh]">
        <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-emerald-500"></div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue';
import { useRouter } from 'vue-router';
import { useAuthStore } from './stores/auth';
import { connectWebSocket, disconnectWebSocket } from './services/websocket';

const authStore = useAuthStore();
const router = useRouter();
const notification = ref(null);

const handleLogout = async () => {
  await authStore.logout();
  router.push('/auth');
};

const setupWebSocket = () => {
  if (authStore.isAuthenticated && authStore.user?.userId) {
    connectWebSocket(authStore.user.userId, (msg) => {
      notification.value = msg;
      // Auto-hide after 10 seconds
      setTimeout(() => { notification.value = null; }, 10000);
    });
  } else {
    disconnectWebSocket();
  }
};

onMounted(async () => {
  await authStore.checkSession();
  setupWebSocket();
});

// Watch for authentication changes to connect/disconnect socket
watch(() => authStore.isAuthenticated, () => {
  setupWebSocket();
});
</script>
