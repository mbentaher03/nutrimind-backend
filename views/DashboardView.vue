<template>
  <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-10">
    <div class="grid grid-cols-1 lg:grid-cols-3 gap-8">
      
      <!-- Left Column: Forms -->
      <div class="lg:col-span-1 space-y-8">
        <div class="bg-white rounded-2xl shadow-sm border border-slate-200 overflow-hidden relative">
          <div class="h-1 w-full bg-gradient-to-r from-emerald-400 to-teal-500"></div>
          <div class="p-6">
            <h3 class="text-lg font-semibold text-slate-800 mb-4 flex items-center">
              <svg class="w-5 h-5 mr-2 text-emerald-500" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6v6m0 0v6m0-6h6m-6 0H6"></path></svg>
              Log Meal
            </h3>
            <MealForm @meal-logged="fetchData" />
          </div>
        </div>

        <div class="bg-white rounded-2xl shadow-sm border border-slate-200 overflow-hidden relative">
           <div class="h-1 w-full bg-gradient-to-r from-indigo-400 to-purple-500"></div>
           <div class="p-6">
            <h3 class="text-lg font-semibold text-slate-800 mb-4 flex items-center">
              <svg class="w-5 h-5 mr-2 text-indigo-500" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M14.828 14.828a4 4 0 01-5.656 0M9 10h.01M15 10h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>
              Log Mood
            </h3>
            <MoodForm @mood-logged="fetchData" />
          </div>
        </div>
      </div>

      <!-- Right Column: History -->
      <div class="lg:col-span-2 space-y-8">
        <!-- Dashboard Stats -->
        <div class="grid grid-cols-2 gap-4">
            <div class="bg-white p-6 rounded-2xl shadow-sm border border-slate-200 flex items-center justify-between">
                <div>
                    <p class="text-sm font-medium text-slate-500 mb-1">Total Meals</p>
                    <h4 class="text-3xl font-bold text-slate-800">{{ meals.length }}</h4>
                </div>
                <div class="p-3 bg-emerald-50 rounded-full">
                     <svg class="w-8 h-8 text-emerald-500" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 3h2l.4 2M7 13h10l4-8H5.4M7 13L5.4 5M7 13l-2.293 2.293c-.63.63-.184 1.707.707 1.707H17m0 0a2 2 0 100 4 2 2 0 000-4zm-8 2a2 2 0 11-4 0 2 2 0 014 0z"></path></svg>
                </div>
            </div>
            <div class="bg-white p-6 rounded-2xl shadow-sm border border-slate-200 flex items-center justify-between">
                <div>
                    <p class="text-sm font-medium text-slate-500 mb-1">Total Moods</p>
                    <h4 class="text-3xl font-bold text-slate-800">{{ moods.length }}</h4>
                </div>
                <div class="p-3 bg-indigo-50 rounded-full">
                     <svg class="w-8 h-8 text-indigo-500" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4.318 6.318a4.5 4.5 0 000 6.364L12 20.364l7.682-7.682a4.5 4.5 0 00-6.364-6.364L12 7.636l-1.318-1.318a4.5 4.5 0 00-6.364 0z"></path></svg>
                </div>
            </div>
        </div>

        <div class="bg-white rounded-2xl shadow-sm border border-slate-200 overflow-hidden">
          <div class="px-6 py-5 border-b border-slate-200 bg-slate-50 flex justify-between items-center">
            <h3 class="text-lg font-semibold text-slate-800">Recent Activity</h3>
            <button @click="fetchData" class="text-sm text-emerald-600 hover:text-emerald-700 font-medium transition-colors flex items-center">
                <svg class="w-4 h-4 mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15"></path></svg>
                Refresh
            </button>
          </div>
          
          <div class="p-0">
            <div v-if="loading" class="p-10 flex justify-center">
              <div class="animate-spin rounded-full h-8 w-8 border-b-2 border-emerald-500"></div>
            </div>
            
            <div v-else-if="combinedTimeline.length === 0" class="p-10 text-center text-slate-500 flex flex-col items-center">
              <svg class="w-12 h-12 text-slate-300 mb-3" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M20 13V6a2 2 0 00-2-2H6a2 2 0 00-2 2v7m16 0v5a2 2 0 01-2 2H6a2 2 0 01-2-2v-5m16 0h-2.586a1 1 0 00-.707.293l-2.414 2.414a1 1 0 01-.707.293h-3.172a1 1 0 01-.707-.293l-2.414-2.414A1 1 0 006.586 13H4"></path></svg>
              No activity logged yet. Start by adding a meal or mood!
            </div>

            <ul v-else class="divide-y divide-slate-100">
              <li v-for="item in combinedTimeline" :key="item.id + item.type" class="p-6 hover:bg-slate-50 transition-colors">
                <div class="flex items-start space-x-4">
                  <!-- Icon based on type -->
                  <div v-if="item.type === 'meal'" class="flex-shrink-0 w-10 h-10 rounded-full bg-emerald-100 flex items-center justify-center text-emerald-600">
                    <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 15a2 2 0 01-2 2H7l-4 4V5a2 2 0 012-2h14a2 2 0 012 2v10z"></path></svg>
                  </div>
                  <div v-else class="flex-shrink-0 w-10 h-10 rounded-full bg-indigo-100 flex items-center justify-center text-indigo-600">
                    <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M14.828 14.828a4 4 0 01-5.656 0M9 10h.01M15 10h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>
                  </div>
                  
                  <div class="flex-1 min-w-0">
                    <div class="flex justify-between items-baseline mb-1">
                      <p class="text-sm font-semibold text-slate-900 truncate">
                        {{ item.type === 'meal' ? item.mealType : item.moodType }}
                      </p>
                      <p class="text-xs text-slate-500 whitespace-nowrap">
                        {{ new Date(item.loggedAt).toLocaleString() }}
                      </p>
                    </div>
                    
                    <!-- Content -->
                    <div v-if="item.type === 'meal'" class="text-sm text-slate-600">
                        <p class="font-medium text-slate-800">{{ item.description }}</p>
                        <p class="mt-1 inline-flex items-center px-2 py-0.5 rounded text-xs font-medium bg-emerald-100 text-emerald-800">
                          {{ item.calories }} kcal
                        </p>
                    </div>
                    <div v-else class="text-sm text-slate-600">
                        <p v-if="item.notes" class="italic text-slate-500 mb-1">"{{ item.notes }}"</p>
                        <div class="flex items-center mt-1">
                            <span class="text-xs font-medium mr-2 text-slate-500">Intensity:</span>
                            <div class="w-32 bg-slate-200 rounded-full h-2.5 overflow-hidden">
                                <div class="h-2.5 rounded-full" 
                                    :class="getIntensityColor(item.intensity)"
                                    :style="`width: ${item.intensity * 10}%`"></div>
                            </div>
                            <span class="text-xs font-medium ml-2 text-slate-700">{{ item.intensity }}/10</span>
                        </div>
                    </div>
                  </div>
                  
                  <div class="flex-shrink-0 ml-4">
                      <button @click="deleteItem(item)" class="text-slate-400 hover:text-rose-500 transition-colors p-1">
                           <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"></path></svg>
                      </button>
                  </div>
                </div>
              </li>
            </ul>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import api from '../services/api';
import MealForm from '../components/MealForm.vue';
import MoodForm from '../components/MoodForm.vue';

const meals = ref([]);
const moods = ref([]);
const loading = ref(true);

const combinedTimeline = computed(() => {
  const combined = [
    ...meals.value.map(m => ({ ...m, type: 'meal' })),
    ...moods.value.map(m => ({ ...m, type: 'mood' }))
  ];
  // Sort descending by loggedAt
  return combined.sort((a, b) => new Date(b.loggedAt) - new Date(a.loggedAt));
});

const getIntensityColor = (intensity) => {
    if (intensity <= 3) return 'bg-emerald-500';
    if (intensity <= 6) return 'bg-yellow-400';
    if (intensity <= 8) return 'bg-orange-500';
    return 'bg-rose-500';
};

const fetchData = async () => {
  loading.value = true;
  try {
    const [mealsRes, moodsRes] = await Promise.all([
      api.get('/meals'),
      api.get('/moods')
    ]);
    meals.value = mealsRes.data;
    moods.value = moodsRes.data;
  } catch (error) {
    console.error("Failed to fetch data:", error);
  } finally {
    loading.value = false;
  }
};

const deleteItem = async (item) => {
    if(!confirm("Are you sure you want to delete this entry?")) return;
    try {
        if(item.type === 'meal') {
            await api.delete(`/meals/${item.id}`);
        } else {
            await api.delete(`/moods/${item.id}`);
        }
        await fetchData(); // refresh list
    } catch (error) {
        console.error("Failed to delete", error);
        alert("Failed to delete entry.");
    }
}

onMounted(() => {
  fetchData();
});
</script>
