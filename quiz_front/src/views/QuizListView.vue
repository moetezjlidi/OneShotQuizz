<script setup lang="ts">
import {ref, onMounted, onUnmounted, watch} from 'vue';
import {getQuizzesByCategory} from '@/service/QuizService';
import {isAuthenticated} from '@/service/authenticationService.ts';
import {CategoryType, type QuizResponse, type PageResponse} from '@/types/quiz';
import { categories, getCategoryLabel, formatTime } from "@/utils/quizUtils.ts"

const quizzes = ref<QuizResponse[]>([]);
const currentPage = ref(0);
const totalPages = ref(0);
const pageSize = 12;
const loading = ref(true);
const error = ref('');
const currentCategory = ref<CategoryType | undefined>(undefined);

const isAuth = ref(false);

const checkAuth = () => {
  isAuth.value = isAuthenticated();
}

onMounted(() => {
  checkAuth();
  window.addEventListener('auth-changed', checkAuth);
  loadQuizzes();
});

onUnmounted(() => {
  window.removeEventListener('auth-changed', checkAuth);
});

const nextPage = () => {
  if (currentPage.value < totalPages.value - 1) {
    currentPage.value++;
    loadQuizzes();
  }
}

const prevPage = () => {
  if (currentPage.value > 0) {
    currentPage.value--;
    loadQuizzes();
  }
}

const loadQuizzes = async () => {
  try {
    loading.value = true;
    error.value = '';
    const page: PageResponse<QuizResponse> = await getQuizzesByCategory(currentCategory.value, currentPage.value, pageSize.valueOf());

    quizzes.value = page.content;
    totalPages.value = page.totalPages;
  } catch (err: any) {
    console.error('Erreur lors du chargement des quiz:', err);
    error.value = err.response?.data?.message || 'Erreur lors du chargement des quiz';
  } finally {
    loading.value = false;
  }
};

watch(currentCategory, () => {
  currentPage.value = 0;
  loadQuizzes();
})

onMounted(() => {
  loadQuizzes();
});

</script>

<template>
  <div class="display-list-quiz">

    <div class="header">
      <h1 class>Quiz disponibles</h1>
    </div>

    <div class="filter">
      <label for="category">Catégorie</label>
      <select id="category" v-model="currentCategory">
        <option :value="undefined">Toutes</option>
        <option
          v-for="cat in categories"
          :key="cat.value"
          :value="cat.value"
        >
          {{ cat.label }}
        </option>
      </select>
    </div>

    <div v-if="loading" class="loading">
      <p>Chargement des quiz...</p>
    </div>

    <div v-else-if="error" class="error-message">
      {{ error }}
    </div>

    <div v-else-if="quizzes.length === 0" class="empty-state">
      <div class="empty-icon">📝</div>
      <h2>Aucun quiz trouvé</h2>
      <p>Essayez une autre catégorie.</p>
    </div>

    <div v-else class="quizzes-grid">
      <div
        v-for="quiz in quizzes"
        :key="quiz.id"
        class="quiz-card"
      >
        <div class="quiz-card-header">
          <h3 class="quiz-card-title">{{ quiz.title }}</h3>
        </div>

        <p class="quiz-card-description">
          {{ quiz.description }}
        </p>

        <div class="quiz-card-meta">
          <span class="meta-item">
            📁 {{ getCategoryLabel(quiz.category) }}
          </span>
          <span class="meta-item">
            ⏱️ {{ formatTime(quiz.timeLimitSeconds) }}
          </span>
          <span class="meta-item">
            ❓ {{ quiz.questionCount }} question{{ quiz.questionCount > 1 ? 's' : '' }}
          </span>

          <span class="meta-item">
            👍 {{ quiz.upvoteCount }} upvote{{ quiz.upvoteCount > 1 ? 's' : '' }}
          </span>
          <span class="meta-item">
            <span class="meta-icon">👤</span>
            {{ quiz.nbParticipation }}
          </span>
        </div>

        <div class="quiz-card-actions">

          <button
            v-if="isAuth && quiz.hasUserAttempted"
            class="btn-already-attempted"
            disabled
          >
            ✅ Déjà passé
          </button>

          <router-link
            v-if="isAuth && !quiz.hasUserAttempted"
            :to="`/quiz/${quiz.id}/take`"
            class="btn-start-quiz"
          >
            🎯 Commencer le quiz
          </router-link>

          <router-link
            v-if="!isAuth"
            to="/login"
            class="btn-login-quiz"
          >
            🔒 Connectez-vous pour passer ce quiz
          </router-link>
        </div>
      </div>
    </div>

    <div class="page-footer">
      <div v-if="totalPages > 1" class="pagination">
        <button @click="prevPage" :disabled="currentPage === 0" class="btn btn-cancel">
          Précédent
        </button>

        <span>
          Page {{ currentPage + 1 }} / {{ totalPages }}
        </span>

        <button @click="nextPage" :disabled="currentPage >= totalPages - 1" class="btn btn-validate">
          Suivant
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped>

  .btn-login-quiz {
  display: block;
  width: 100%;
  padding: 0.75rem 1rem;
  background: linear-gradient(135deg, #FF5722 0%, #FF7043 100%);
  color: white;
  text-align: center;
  text-decoration: none;
  border-radius: 8px;
  font-weight: 600;
  transition: all 0.3s ease;
  border: none;
}

.btn-login-quiz:hover {
  transform: scale(1.02);
  box-shadow: 0 4px 12px rgba(255, 87, 34, 0.3);
}

.filter {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-bottom: 2rem;
  padding: 1.25rem 1.5rem;
  background: linear-gradient(135deg, #fdf6ec 0%, #f5d4b8 100%);
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.filter label {
  font-weight: 700;
  color: #2b1f12;
  font-size: 1.05rem;
  letter-spacing: 0.3px;
}

.filter select {
  flex: 1;
  padding: 0.75rem 1rem;
  border-radius: 10px;
  border: 2px solid #8b5a2b;
  font-size: 1rem;
  color: #2b1f12;
  background-color: #fff;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.filter select:hover {
  border-color: #7a1f1f;
  box-shadow: 0 0 0 3px rgba(139, 90, 43, 0.1);
}

.filter select:focus {
  outline: none;
  border-color: #7a1f1f;
  box-shadow: 0 0 0 4px rgba(122, 31, 31, 0.15);
}

.btn-start-quiz {
  display: block;
  width: 100%;
  padding: 0.75rem 1rem;
  background: linear-gradient(135deg, #4CAF50 0%, #45a049 100%);
  color: white;
  text-align: center;
  text-decoration: none;
  border-radius: 8px;
  font-weight: 600;
  transition: all 0.3s ease;
  border: none;
  cursor: pointer;
}

.btn-already-attempted {
  display: block;
  width: 100%;
  padding: 0.75rem 1rem;
  background: #95a5a6;
  color: white;
  text-align: center;
  border-radius: 8px;
  font-weight: 600;
  border: none;
  cursor: not-allowed;
  opacity: 0.7;
}

.btn-start-quiz:hover {
  transform: scale(1.02);
  box-shadow: 0 4px 12px rgba(76, 175, 80, 0.3);
}

</style>
