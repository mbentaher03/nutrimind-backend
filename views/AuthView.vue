<template>
  <div class="min-h-screen flex items-center justify-center py-12 px-4 sm:px-6 lg:px-8 bg-gradient-to-br from-emerald-50 to-teal-100">
    <div class="max-w-md w-full space-y-8 bg-white p-10 rounded-2xl shadow-xl border border-emerald-100 relative overflow-hidden">
      <!-- Decorative background elements -->
      <div class="absolute -top-10 -right-10 w-40 h-40 bg-emerald-100 rounded-full blur-3xl opacity-50 pointer-events-none"></div>
      <div class="absolute -bottom-10 -left-10 w-40 h-40 bg-teal-100 rounded-full blur-3xl opacity-50 pointer-events-none"></div>

      <div class="relative z-10">
        <h2 class="text-center text-3xl font-extrabold text-slate-900 mb-2">
          NutriMind <span class="text-emerald-500">AI</span>
        </h2>
        <p class="text-center text-sm text-slate-500 mb-8">
          {{ isLogin ? 'Welcome back! Please sign in.' : 'Create an account to start tracking.' }}
        </p>

        <form class="space-y-6" @submit.prevent="handleSubmit">
          <div v-if="errorMsg" class="bg-rose-50 border-l-4 border-rose-500 p-4 rounded-md">
            <p class="text-sm text-rose-700">{{ errorMsg }}</p>
          </div>

          <div class="space-y-4">
            <div>
              <label for="username" class="block text-sm font-medium text-slate-700">Username</label>
              <input id="username" v-model="form.username" type="text" required
                class="mt-1 appearance-none relative block w-full px-4 py-3 border border-slate-300 placeholder-slate-400 text-slate-900 rounded-lg focus:outline-none focus:ring-2 focus:ring-emerald-500 focus:border-emerald-500 focus:z-10 sm:text-sm transition-all"
                placeholder="johndoe">
            </div>

            <div v-if="!isLogin">
              <label for="email" class="block text-sm font-medium text-slate-700">Email address</label>
              <input id="email" v-model="form.email" type="email" required
                class="mt-1 appearance-none relative block w-full px-4 py-3 border border-slate-300 placeholder-slate-400 text-slate-900 rounded-lg focus:outline-none focus:ring-2 focus:ring-emerald-500 focus:border-emerald-500 focus:z-10 sm:text-sm transition-all"
                placeholder="john@example.com">
            </div>

            <div>
              <label for="password" class="block text-sm font-medium text-slate-700">Password</label>
              <input id="password" v-model="form.password" type="password" required
                class="mt-1 appearance-none relative block w-full px-4 py-3 border border-slate-300 placeholder-slate-400 text-slate-900 rounded-lg focus:outline-none focus:ring-2 focus:ring-emerald-500 focus:border-emerald-500 focus:z-10 sm:text-sm transition-all"
                placeholder="••••••••">
            </div>
          </div>

          <div>
            <button type="submit" :disabled="loading"
              class="group relative w-full flex justify-center py-3 px-4 border border-transparent text-sm font-medium rounded-lg text-white bg-emerald-600 hover:bg-emerald-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-emerald-500 transition-all shadow-md hover:shadow-lg disabled:opacity-70 disabled:cursor-not-allowed">
              <span v-if="loading" class="absolute left-0 inset-y-0 flex items-center pl-3">
                <svg class="animate-spin h-5 w-5 text-emerald-300" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
                  <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
                  <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
                </svg>
              </span>
              {{ isLogin ? 'Sign In' : 'Register' }}
            </button>
          </div>
        </form>

        <div class="mt-6 text-center">
          <button @click="toggleMode" class="text-sm font-medium text-emerald-600 hover:text-emerald-500 transition-colors">
            {{ isLogin ? "Don't have an account? Sign up" : "Already have an account? Sign in" }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue';
import { useRouter } from 'vue-router';
import { useAuthStore } from '../stores/auth';

const router = useRouter();
const authStore = useAuthStore();

const isLogin = ref(true);
const loading = ref(false);
const errorMsg = ref('');

const form = reactive({
  username: '',
  email: '',
  password: ''
});

const toggleMode = () => {
  isLogin.value = !isLogin.value;
  errorMsg.value = '';
  form.password = '';
};

const handleSubmit = async () => {
  loading.value = true;
  errorMsg.value = '';

  try {
    if (isLogin.value) {
      await authStore.login(form.username, form.password);
      router.push('/dashboard');
    } else {
      await authStore.register(form.username, form.email, form.password);
      // Automatically log them in after registration
      await authStore.login(form.username, form.password);
      router.push('/dashboard');
    }
  } catch (error) {
    if (error.response && error.response.data) {
      // Handle validation errors format
      if (error.response.data.error) {
          errorMsg.value = error.response.data.error;
      } else {
          // If it's a map of validation errors
          const vals = Object.values(error.response.data);
          errorMsg.value = vals.length > 0 ? vals[0] : 'An error occurred';
      }
    } else {
      errorMsg.value = 'Failed to connect to the server.';
    }
  } finally {
    loading.value = false;
  }
};
</script>
