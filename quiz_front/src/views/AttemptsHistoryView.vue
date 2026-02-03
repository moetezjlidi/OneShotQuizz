<template>
  <div class="display-list-quiz">
    <!-- Header -->
   <div class="header">
      <h1>👋 Bonjour {{ username }}</h1>
      <span class="subtitle">Voici votre historique de quiz</span>
    </div>
        <!-- Loading -->
    <div v-if="loading" class="loading">
      <p>Chargement de votre historique...</p>
    </div>

    <!-- Error -->
    <div v-else-if="error" class="error-message">
      <p>{{ error }}</p>
    </div>

    <!-- Empty state -->
    <div v-else-if="attempts.length === 0" class="empty-state">
      <p>Vous n'avez pas encore passé de quiz.</p>
      <button @click="$router.push('/quizzes')" class="btn-start-quiz">
        🎯 Découvrir les quiz
      </button>
    </div>

    <!-- Attempts list -->
    <div v-else class="quizzes-grid">
      <div
        v-for="attempt in attempts"
        :key="attempt.id"
        class="quiz-card"
        @click="viewAttemptDetail(attempt.id)"
      >
        <!-- Card header -->
        <div class="quiz-card-header">
          <h3 class="quiz-card-title">
            {{ attempt.quizTitle }}
          </h3>
        </div>

        <!-- Description -->
        <p class="quiz-card-description">
          Résultat obtenu lors de votre tentative
        </p>

        <!-- Meta -->
        <div class="quiz-card-meta">
          <span class="meta-item">
            📅 {{ formatDate(attempt.completedAt) }}
          </span>

          <span class="meta-item">
            ❓ {{ attempt.totalQuestions }} questions
          </span>

          <span class="meta-item">
            ✅ {{ attempt.correctAnswers }} bonnes réponses
          </span>

          <span class="meta-item">
            🎯 {{ Math.round(attempt.score) }}%
          </span>
        </div>

        <!-- Actions -->
        <div class="quiz-card-actions">
          <button class="btn-start-quiz">
            📄 Voir les détails
          </button>
        </div>
      </div>
    </div>
    <!-- Pagination -->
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


<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { getUserAttempts } from '@/service/QuizService';
import type { AttemptDTO, PageResponse } from '@/types/quiz';

const router = useRouter();

const attempts = ref<AttemptDTO[]>([]);
const loading = ref(true);
const error = ref<string | null>(null);


const currentPage = ref(0);
const totalPages = ref(0);
const pageSize = 5;
const username = ref('');

const checkAuth = () => {
  username.value = localStorage.getItem('username') || '';
};

onMounted(async () => {
  checkAuth();
  await loadAttempts();
});

const loadAttempts = async () => {
  try {
    loading.value = true;
    error.value = null;
     const page: PageResponse<AttemptDTO> =
      await getUserAttempts(currentPage.value, pageSize);
    attempts.value = page.content;
    totalPages.value = page.totalPages;
  } catch (err: unknown) {
    console.error('Error loading attempts:', err);
    error.value = (err as {response?: {data?: {message?: string}}})?.response?.data?.message ||
                   'Impossible de charger votre historique';
  } finally {
    loading.value = false;
  }
};

const nextPage = () => {
  if (currentPage.value < totalPages.value - 1) {
    currentPage.value++;
    loadAttempts();
  }
};

const prevPage = () => {
  if (currentPage.value > 0) {
    currentPage.value--;
    loadAttempts();
  }
};

const viewAttemptDetail = (attemptId: number) => {
  router.push(`/attempts/${attemptId}`);
};

const formatDate = (dateString: string): string => {
  const date = new Date(dateString);
  return date.toLocaleDateString('fr-FR', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  });
};

</script>

<style scoped>
  .page-footer {
  margin-top: 3rem;
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 1rem;
}
.header {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  margin-bottom: 2rem;
  padding: 2rem;
  background: linear-gradient(135deg, #fdf6ec 0%, #f5d4b8 100%);
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(139, 90, 43, 0.12);
}

.header h1 {
  color: #2b1f12;
  font-size: 2rem;
  font-weight: 700;
  margin-bottom: 0.5rem;
}

.header .subtitle {
  font-size: 1.1rem;
  font-weight: 500;
  color: #6b5d4f;
  margin: 0;
}
</style>
