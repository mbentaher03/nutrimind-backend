<template>
  <form @submit.prevent="submitMeal" class="space-y-4">
    <div v-if="error" class="text-sm text-rose-600 bg-rose-50 p-3 rounded-md">{{ error }}</div>
    <div v-if="success" class="text-sm text-emerald-600 bg-emerald-50 p-3 rounded-md">Meal logged successfully!</div>

    <div>
      <label class="block text-sm font-medium text-slate-700 mb-1">Meal Type</label>
      <div class="grid grid-cols-2 gap-3">
        <label v-for="type in mealTypes" :key="type" 
               class="cursor-pointer">
            <input type="radio" v-model="form.mealType" :value="type" class="sr-only peer">
            <div class="text-center px-3 py-2 border border-slate-200 rounded-lg text-sm font-medium text-slate-600 peer-checked:bg-emerald-50 peer-checked:border-emerald-500 peer-checked:text-emerald-700 hover:bg-slate-50 transition-colors">
                {{ type }}
            </div>
        </label>
      </div>
    </div>

    <div>
      <label for="description" class="block text-sm font-medium text-slate-700 mb-1">What did you eat?</label>
      <input id="description" v-model="form.description" type="text" required
        class="appearance-none block w-full px-3 py-2 border border-slate-300 rounded-md shadow-sm placeholder-slate-400 focus:outline-none focus:ring-emerald-500 focus:border-emerald-500 sm:text-sm"
        placeholder="e.g., Avocado toast and 2 coffees">
    </div>

    <div>
      <label for="calories" class="block text-sm font-medium text-slate-700 mb-1">Calories (estimated)</label>
      <div class="relative rounded-md shadow-sm">
          <input id="calories" v-model.number="form.calories" type="number" required min="0"
            class="appearance-none block w-full px-3 py-2 border border-slate-300 rounded-md focus:outline-none focus:ring-emerald-500 focus:border-emerald-500 sm:text-sm"
            placeholder="450">
          <div class="absolute inset-y-0 right-0 pr-3 flex items-center pointer-events-none">
              <span class="text-slate-500 sm:text-sm">kcal</span>
          </div>
      </div>
    </div>

    <button type="submit" :disabled="loading"
      class="w-full flex justify-center py-2 px-4 border border-transparent rounded-md shadow-sm text-sm font-medium text-white bg-emerald-600 hover:bg-emerald-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-emerald-500 transition-colors disabled:opacity-50">
      <span v-if="loading">Saving...</span>
      <span v-else>Save Meal</span>
    </button>
  </form>
</template>

<script setup>
import { reactive, ref } from 'vue';
import api from '../services/api';

const emit = defineEmits(['meal-logged']);

const mealTypes = ['BREAKFAST', 'LUNCH', 'DINNER', 'SNACK'];
const loading = ref(false);
const error = ref('');
const success = ref(false);

const form = reactive({
  mealType: 'LUNCH',
  description: '',
  calories: null
});

const submitMeal = async () => {
  loading.value = true;
  error.value = '';
  success.value = false;

  try {
    await api.post('/meals', form);
    success.value = true;
    form.description = '';
    form.calories = null;
    emit('meal-logged');
    
    setTimeout(() => { success.value = false; }, 3000);
  } catch (err) {
    error.value = err.response?.data?.error || 'Failed to log meal. Please check inputs.';
  } finally {
    loading.value = false;
  }
};
</script>
