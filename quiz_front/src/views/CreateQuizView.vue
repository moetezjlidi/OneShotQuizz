<template>
  <div class="create-quiz-container">
    <div class="create-quiz-card">
      <h1 class="page-title">Créer un nouveau quiz</h1>

      <form @submit.prevent="handleSubmit" class="quiz-form">
        <div class="form-group">
          <label for="title" class="form-label">Titre du quiz *</label>
          <input
            id="title"
            v-model="formData.title"
            type="text"
            class="form-input"
            placeholder="Ex: Quiz de culture générale"
            required
          />
        </div>

        <div class="form-group">
          <label for="description" class="form-label">Description *</label>
          <textarea
            id="description"
            v-model="formData.description"
            class="form-textarea"
            placeholder="Décrivez votre quiz..."
            rows="4"
            required
          ></textarea>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label for="category" class="form-label">Catégorie *</label>
            <select
              id="category"
              v-model="formData.category"
              class="form-select"
              required
            >
              <option value="">Sélectionnez une catégorie</option>
              <option
                v-for="category in categories"
                :key="category.value"
                :value="category.value"
              >
                {{ category.label }}
              </option>
            </select>
          </div>

          <div class="form-group">
            <label for="timeLimit" class="form-label">Temps limite (minutes) *</label>
            <input
              id="timeLimit"
              v-model.number="timeLimitMinutes"
              type="number"
              class="form-input"
              min="1"
              max="180"
              placeholder="Ex: 30"
              required
            />
          </div>
        </div>

        <div v-if="error" class="error-message">
          {{ error }}
        </div>

        <div class="form-actions">
          <button
            type="button"
            @click="router.push('/')"
            class="btn btn-cancel"
            :disabled="loading"
          >
            Annuler
          </button>
          <button
            type="submit"
            class="btn btn-validate"
            :disabled="loading"
          >
            {{ loading ? 'Création en cours...' : 'Créer le quiz' }}
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue';
import { useRouter } from 'vue-router';
import { createQuiz } from '@/service/QuizService';
import { CategoryType } from '@/types/quiz';
import type { CreateQuizRequest } from '@/types/quiz';
import { categories } from '@/utils/quizUtils';

const router = useRouter();

const formData = ref<CreateQuizRequest>({
  title: '',
  description: '',
  timeLimitSeconds: 1800, // 30 minutes par défaut
  category: '' as CategoryType,
});

const timeLimitMinutes = computed({
  get: () => Math.floor(formData.value.timeLimitSeconds / 60),
  set: (value: number) => {
    formData.value.timeLimitSeconds = value * 60;
  },
});

const loading = ref(false);
const error = ref('');

const handleSubmit = async () => {
  try {
    loading.value = true;
    error.value = '';

    const response = await createQuiz(formData.value);

    router.push(`/quiz/${response.id}`);
    console.log('Quiz créé avec succès:', response);
  } catch (err: any) {
    error.value = err.response?.data?.message || 'Une erreur est survenue lors de la création du quiz';
    console.error('Erreur lors de la création du quiz:', err);
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.create-quiz-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 2rem;
  background: linear-gradient(135deg, #fdf6ec 0%, #f7e6d3 50%, #f5d4b8 100%);
}

.create-quiz-card {
  background: white;
  border-radius: 16px;
  box-shadow: 0 8px 32px rgba(139, 90, 43, 0.15);
  padding: 3rem;
  width: 100%;
  max-width: 700px;
  border: 2px solid #e6dcc9;
}

.quiz-form {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1.5rem;
}

.form-label {
  font-weight: 600;
  color: #2b1f12;
}

.form-select {
  cursor: pointer;
  background-color: white;
}

.form-actions {
  display: flex;
  gap: 1rem;
  margin-top: 1rem;
}

.form-actions .btn {
  flex: 1;
}

@media (max-width: 640px) {
  .create-quiz-card {
    padding: 2rem;
  }

  .form-row {
    grid-template-columns: 1fr;
  }
}
</style>
