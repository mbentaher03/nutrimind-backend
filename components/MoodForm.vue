<template>
  <form @submit.prevent="submitMood" class="space-y-5">
    <div v-if="error" class="text-sm text-rose-600 bg-rose-50 p-3 rounded-md">{{ error }}</div>
    <div v-if="success" class="text-sm text-indigo-600 bg-indigo-50 p-3 rounded-md">Mood logged successfully!</div>

    <div>
      <label class="block text-sm font-medium text-slate-700 mb-2">How are you feeling?</label>
      <div class="grid grid-cols-3 gap-2">
        <label v-for="type in moodTypes" :key="type" class="cursor-pointer">
            <input type="radio" v-model="form.moodType" :value="type" class="sr-only peer">
            <div class="text-center px-2 py-2 border border-slate-200 rounded-lg text-xs font-medium text-slate-600 transition-colors"
                 :class="{
                    'peer-checked:bg-indigo-50 peer-checked:border-indigo-500 peer-checked:text-indigo-700': type !== 'STRESSED',
                    'peer-checked:bg-rose-50 peer-checked:border-rose-500 peer-checked:text-rose-700': type === 'STRESSED',
                    'hover:bg-slate-50': true
                 }">
                {{ type }}
            </div>
        </label>
      </div>
      <!-- Warning if Stressed -->
      <p v-if="form.moodType === 'STRESSED'" class="mt-2 text-xs text-rose-500 flex items-center animate-pulse">
          <svg class="w-3 h-3 mr-1" fill="currentColor" viewBox="0 0 20 20"><path fill-rule="evenodd" d="M8.257 3.099c.765-1.36 2.722-1.36 3.486 0l5.58 9.92c.75 1.334-.213 2.98-1.742 2.98H4.42c-1.53 0-2.493-1.646-1.743-2.98l5.58-9.92zM11 13a1 1 0 11-2 0 1 1 0 012 0zm-1-8a1 1 0 00-1 1v3a1 1 0 002 0V6a1 1 0 00-1-1z" clip-rule="evenodd"></path></svg>
          We're sorry to hear that. A notification will be sent.
      </p>
    </div>

    <div>
      <label for="intensity" class="block text-sm font-medium text-slate-700 mb-1 flex justify-between">
          <span>Intensity</span>
          <span class="text-indigo-600 font-bold">{{ form.intensity }} / 10</span>
      </label>
      <input id="intensity" v-model.number="form.intensity" type="range" min="1" max="10" step="1"
        class="w-full h-2 bg-slate-200 rounded-lg appearance-none cursor-pointer accent-indigo-600">
      <div class="flex justify-between text-xs text-slate-400 mt-1">
          <span>Mild</span>
          <span>Moderate</span>
          <span>Severe</span>
      </div>
    </div>

    <div>
      <label for="notes" class="block text-sm font-medium text-slate-700 mb-1">Notes (Optional)</label>
      <textarea id="notes" v-model="form.notes" rows="2"
        class="appearance-none block w-full px-3 py-2 border border-slate-300 rounded-md shadow-sm placeholder-slate-400 focus:outline-none focus:ring-indigo-500 focus:border-indigo-500 sm:text-sm"
        placeholder="Any specific thoughts?"></textarea>
    </div>

    <button type="submit" :disabled="loading"
      class="w-full flex justify-center py-2 px-4 border border-transparent rounded-md shadow-sm text-sm font-medium text-white transition-colors disabled:opacity-50"
      :class="form.moodType === 'STRESSED' ? 'bg-rose-600 hover:bg-rose-700 focus:ring-rose-500' : 'bg-indigo-600 hover:bg-indigo-700 focus:ring-indigo-500'">
      <span v-if="loading">Saving...</span>
      <span v-else>Save Mood</span>
    </button>
  </form>
</template>

<script setup>
import { reactive, ref } from 'vue';
import api from '../services/api';

const emit = defineEmits(['mood-logged']);

const moodTypes = ['HAPPY', 'SAD', 'STRESSED', 'RELAXED', 'ANXIOUS', 'ENERGETIC'];
const loading = ref(false);
const error = ref('');
const success = ref(false);

const form = reactive({
  moodType: 'RELAXED',
  intensity: 5,
  notes: ''
});

const submitMood = async () => {
  loading.value = true;
  error.value = '';
  success.value = false;

  try {
    await api.post('/moods', form);
    success.value = true;
    form.notes = '';
    form.intensity = 5;
    emit('mood-logged');
    
    setTimeout(() => { success.value = false; }, 3000);
  } catch (err) {
    error.value = err.response?.data?.error || 'Failed to log mood. Please check inputs.';
  } finally {
    loading.value = false;
  }
};
</script>
