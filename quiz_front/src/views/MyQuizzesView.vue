<template>
  <div class="display-list-quiz">
    <div class="header">
      <h1 class>Mes quiz</h1>
      <button v-if="quizzes.length > 0" @click="router.push('/quiz/create')" class="btn btn-validate">
        Créer un nouveau quiz
      </button>
    </div>

    <div v-if="loading" class="loading">
      <p>Chargement de vos quiz...</p>
    </div>

    <div v-else-if="error" class="error-message">
      {{ error }}
    </div>

    <div v-else-if="quizzes.length === 0" class="empty-state">
      <div class="empty-icon">📝</div>
      <h2>Vous n'avez pas encore créé de quiz</h2>
      <p>Commencez par créer votre premier quiz pour partager vos connaissances !</p>
      <button @click="router.push('/quiz/create')" class="btn btn-validate">
        Créer mon premier quiz
      </button>
    </div>

    <div v-else class="quizzes-grid">
      <div
        v-for="quiz in quizzes"
        :key="quiz.id"
        class="quiz-card"
        @click="goToQuiz(quiz.id)"
      >
        <div class="quiz-card-header">
          <h3 class="quiz-card-title">{{ quiz.title }}</h3>
          <span class="quiz-status" :class="'status-' + quiz.status.toLowerCase()">
            {{ getStatusLabel(quiz.status) }}
          </span>
        </div>

        <p class="quiz-card-description">{{ quiz.description }}</p>

        <div class="quiz-card-meta">
          <span class="meta-item">
            <span class="meta-icon">📁</span>
            {{ getCategoryLabel(quiz.category) }}
          </span>
          <span class="meta-item">
            <span class="meta-icon">⏱️</span>
            {{ formatTime(quiz.timeLimitSeconds) }}
          </span>
          <span class="meta-item">
            <span class="meta-icon">❓</span>
            {{ quiz.questionCount }} question{{ quiz.questionCount > 1 ? 's' : '' }}
          </span>
          <span class="meta-item">
            <span class="meta-icon">👤</span>
            {{ quiz.nbParticipation }}
          </span>
        </div>

        <div v-if="quiz.status === 'DRAFT'" class="quiz-card-actions">
          <button
            @click.stop="handlePublishQuiz(quiz.id)"
            class="btn btn-publish"
            :disabled="publishing === quiz.id || quiz.questionCount === 0"
            :title="quiz.questionCount === 0
            ? 'Il faut au moins une question pour publier le quiz'
            : ''"
          >
            {{ publishing === quiz.id ? 'Publication...' : 'Publier' }}
          </button>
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

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { getMyQuizzes, publishQuiz } from '@/service/QuizService';
import type {PageResponse, QuizResponse} from '@/types/quiz';
import { getCategoryLabel, getStatusLabel, formatTime } from '@/utils/quizUtils';

const router = useRouter();

const quizzes = ref<QuizResponse[]>([]);
const loading = ref(true);
const error = ref('');
const currentPage = ref(0);
const totalPages = ref(0);
const pageSize = 12;
const publishing = ref<number | null>(null);


const goToQuiz = (id: number) => {
  router.push(`/quiz/${id}`);
};

const handlePublishQuiz = async (quizId: number) => {
  try {
    publishing.value = quizId;
    await publishQuiz(quizId);
    // Recharger la liste des quiz pour afficher le nouveau statut
    await loadQuizzes();
  } catch (err: any) {
    console.error('Erreur lors de la publication du quiz:', err);
    const errorMessage = err.response?.data?.message || 'Erreur lors de la publication du quiz';
    alert(errorMessage);
  } finally {
    publishing.value = null;
  }
};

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
    const page: PageResponse<QuizResponse> = await getMyQuizzes(currentPage.value, pageSize.valueOf());

    quizzes.value = page.content;
    totalPages.value = page.totalPages;
  } catch (err: any) {
    console.error('Erreur lors du chargement des quiz:', err);
    error.value = err.response?.data?.message || 'Erreur lors du chargement de vos quiz';
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  loadQuizzes();
});
</script>

<style scoped>


.quiz-status {
  padding: 0.25rem 0.75rem;
  border-radius: 12px;
  font-size: 0.75rem;
  font-weight: 600;
  text-transform: uppercase;
  white-space: nowrap;
}

.status-draft {
  background-color: #fff3cd;
  color: #856404;
}

.status-published {
  background-color: #d1e7dd;
  color: #0f5132;
}

.status-archived {
  background-color: #e2e3e5;
  color: #41464b;
}


.btn-publish {
  background-color: #28a745;
  color: white;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.875rem;
  font-weight: 500;
  transition: all 0.2s;
  width: 100%;
}

.btn-publish:hover:not(:disabled) {
  background-color: #218838;
}

.btn-publish:disabled {
  background-color: #6c757d;
  cursor: not-allowed;
  opacity: 0.6;
}

.btn {
  white-space: nowrap;
}

</style>
