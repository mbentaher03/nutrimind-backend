<template>
  <div class="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
    <div class="bg-white rounded-3xl shadow-xl border border-slate-100 overflow-hidden relative">
      <!-- Decor -->
      <div class="absolute top-0 right-0 -mt-10 -mr-10 w-40 h-40 bg-gradient-to-br from-indigo-200 to-purple-200 rounded-full blur-3xl opacity-50"></div>
      
      <div class="p-8 md:p-12 relative z-10">
        <div class="text-center mb-10">
            <div class="inline-flex items-center justify-center w-16 h-16 rounded-2xl bg-gradient-to-br from-indigo-500 to-purple-600 text-white shadow-lg mb-6">
                <svg class="w-8 h-8" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9.663 17h4.673M12 3v1m6.364 1.636l-.707.707M21 12h-1M4 12H3m3.343-5.657l-.707-.707m2.828 9.9a5 5 0 117.072 0l-.548.547A3.374 3.374 0 0014 18.469V19a2 2 0 11-4 0v-.531c0-.895-.356-1.754-.988-2.386l-.548-.547z"></path></svg>
            </div>
            <h2 class="text-3xl font-extrabold text-slate-900 tracking-tight">AI Wellness Analysis</h2>
            <p class="mt-4 text-lg text-slate-500 max-w-2xl mx-auto">
                Discover patterns between what you eat and how you feel. Our AI analyzes your weekly logs to give you personalized insights.
            </p>
        </div>

        <div class="flex justify-center mb-12">
          <button 
            @click="analyzeWeek" 
            :disabled="loading"
            class="group relative inline-flex items-center justify-center px-8 py-4 text-lg font-medium text-white transition-all duration-200 bg-gradient-to-r from-indigo-600 to-purple-600 border border-transparent rounded-full shadow-md hover:shadow-lg hover:from-indigo-700 hover:to-purple-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500 disabled:opacity-70 disabled:cursor-not-allowed overflow-hidden"
          >
            <!-- Shimmer effect -->
            <div class="absolute inset-0 w-full h-full -x-full bg-gradient-to-r from-transparent via-white to-transparent opacity-20 group-hover:animate-shimmer"></div>
            
            <span v-if="loading" class="flex items-center">
              <svg class="animate-spin -ml-1 mr-3 h-5 w-5 text-white" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
                <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
                <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
              </svg>
              Analyzing patterns...
            </span>
            <span v-else class="flex items-center">
              <svg class="w-5 h-5 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19.428 15.428a2 2 0 00-1.022-.547l-2.387-.477a6 6 0 00-3.86.517l-.318.158a6 6 0 01-3.86.517L6.05 15.21a2 2 0 00-1.806.547M8 4h8l-1 1v5.172a2 2 0 00.586 1.414l5 5c1.26 1.26.367 3.414-1.415 3.414H4.828c-1.782 0-2.674-2.154-1.414-3.414l5-5A2 2 0 009 10.172V5L8 4z"></path></svg>
              Analyze My Week
            </span>
          </button>
        </div>

        <!-- Error Message -->
        <div v-if="errorMsg" class="mb-8 bg-rose-50 border border-rose-200 rounded-xl p-6 flex items-start">
            <svg class="w-6 h-6 text-rose-500 mt-0.5 mr-3 flex-shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>
            <p class="text-rose-700 font-medium">{{ errorMsg }}</p>
        </div>

        <!-- Results Card -->
        <div v-if="insights" class="transform transition-all duration-500 bg-gradient-to-br from-indigo-50 to-purple-50 rounded-2xl p-8 border border-indigo-100 shadow-inner">
          <div class="flex items-center justify-between mb-6 border-b border-indigo-200 pb-4">
              <h3 class="text-xl font-bold text-indigo-900 flex items-center">
                  <svg class="w-6 h-6 mr-2 text-indigo-600" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 10V3L4 14h7v7l9-11h-7z"></path></svg>
                  Your Weekly Insights
              </h3>
              <span class="inline-flex items-center px-3 py-1 rounded-full text-sm font-medium bg-indigo-100 text-indigo-800">
                  Powered by LLaMA 3
              </span>
          </div>
          <div class="prose prose-indigo text-slate-700 leading-relaxed text-lg whitespace-pre-wrap">
            {{ insights }}
          </div>
        </div>
        
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import api from '../services/api';

const loading = ref(false);
const insights = ref(null);
const errorMsg = ref('');

const analyzeWeek = async () => {
  loading.value = true;
  errorMsg.value = '';
  insights.value = null;

  try {
    const response = await api.post('/analysis/ask');
    insights.value = response.data.insights;
  } catch (error) {
    console.error("Analysis failed:", error);
    errorMsg.value = error.response?.data?.error || "Failed to generate analysis. Make sure you have configured a valid Groq API key in application.properties.";
  } finally {
    loading.value = false;
  }
};
</script>

<style>
@keyframes shimmer {
  100% {
    transform: translateX(100%);
  }
}
.animate-shimmer {
  animation: shimmer 2s infinite;
}
</style>
