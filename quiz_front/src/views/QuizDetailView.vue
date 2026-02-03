<template>
  <div class="display-quiz">
    <div v-if="loading" class="loading">
      Chargement...
    </div>

    <div v-else-if="error" class="error-message">
      {{ error }}
    </div>

    <div v-else-if="quiz">
      <div class="quiz-detail-card">
        <div class="quiz-header">
          <div class="quiz-title-section">
            <h1 class="quiz-title">{{ quiz.title }}</h1>
            <span class="quiz-status" :class="'status-' + quiz.status.toLowerCase()">
            {{ getStatusLabel(quiz.status) }}
          </span>
          </div>

          <div class="quiz-meta">
          <span class="meta-item">
            <strong>Créé par:</strong> {{ quiz.creatorUsername }}
          </span>
            <span class="meta-item">
            <strong>Catégorie:</strong> {{ getCategoryLabel(quiz.category) }}
          </span>
            <span class="meta-item">
            <strong>Temps limite:</strong> {{ formatTime(quiz.timeLimitSeconds) }}
          </span>
            <span class="meta-item">
            <strong>Questions:</strong> {{ questions.length }}
          </span>
          </div>
        </div>

        <div class="quiz-description">
          <h2>Description</h2>
          <p>{{ quiz.description }}</p>
        </div>

        <div class="quiz-actions">
          <button @click="router.push('/my-quizzes')" class="btn btn-cancel">
            Retour à mes quiz
          </button>
          <button @click="showAddQuestionForm = !showAddQuestionForm" class="btn btn-validate">
            {{ showAddQuestionForm ? 'Annuler' : '+ Ajouter une question' }}
          </button>
        </div>
      </div>

      <AddQuestionForm
        v-if="showAddQuestionForm"
        :quiz-id="quiz.id"
        @question-added="handleQuestionAdded"
        @cancel="showAddQuestionForm = false"
      />

      <div v-if="questions.length > 0" class="questions-section">
        <h2 class="section-title">Questions ({{ questions.length }})</h2>

        <div class="questions-list">
          <div
            v-for="(question, index) in questions"
            :key="question.id"
            class="question-card"
          >
            <div class="question-header">
              <div class="question-header-left">
                <span class="question-number">Question {{ index + 1 }}</span>
                <span class="question-type-badge">
                {{ getQuestionTypeLabel(question.type) }}
              </span>
                <span v-if="quiz.nbParticipation>0" class="question-score">
                {{question.nbGoodAnswers / quiz.nbParticipation * 100}}%
              </span>
              </div>
              <div v-if="quiz.status !== QuizStatus.PUBLISHED" class="question-actions">
                <button
                  @click="editQuestion(question.id)"
                  class="btn-action btn-edit"
                  title="Modifier la question"
                >
                  ✏️
                </button>
                <button
                  @click="handleDeleteQuestion(question.id)"
                  class="btn-action btn-delete"
                  :disabled="deletingQuestionId === question.id"
                  title="Supprimer la question"
                >
                  {{ deletingQuestionId === question.id ? '⏳' : '🗑️' }}
                </button>
              </div>
            </div>

            <p class="question-text">{{ question.text }}</p>

            <div class="options-list">
              <div
                v-for="option in question.options"
                :key="option.id"
                class="option-item"
                :class="{ 'correct-option': option.isCorrect }"
              >
              <span class="option-icon">
                {{ option.isCorrect ? '✓' : '○' }}
              </span>
                <span>{{ option.text }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div v-else-if="!showAddQuestionForm" class="empty-questions">
        <p>Aucune question n'a encore été ajoutée à ce quiz.</p>
        <button @click="showAddQuestionForm = true" class="btn btn-validate">
          Ajouter la première question
        </button>
      </div>
    </div>

  </div>
</template>

<script setup lang="ts">
import {ref, onMounted, watch, computed} from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { getQuizById, getQuestions } from '@/service/QuizService';
import {type QuizResponse, type QuestionResponse, QuizStatus} from '@/types/quiz';
import AddQuestionForm from '@/components/AddQuestionForm.vue';
import { getCategoryLabel, getStatusLabel, formatTime, getQuestionTypeLabel } from '@/utils/quizUtils';
import { deleteQuestion } from '@/service/QuizService';

const router = useRouter();
const route = useRoute();

const quiz = ref<QuizResponse | null>(null);
const questions = ref<QuestionResponse[]>([]);
const loading = ref(true);
const error = ref('');
const showAddQuestionForm = ref(false);
const deletingQuestionId = ref<number | null>(null);

watch(quiz, (newQuiz) => {
  if (newQuiz) {
    const username = localStorage.getItem('username')
    const isOwner = username === newQuiz.creatorUsername
    if (!isOwner) {
      router.push('/')
    }
  }
})

const loadQuiz = async () => {
  try {
    loading.value = true;
    error.value = '';

    const id = Number(route.params.id);
    if (isNaN(id)) {
      error.value = 'ID de quiz invalide';
      return;
    }

    quiz.value = await getQuizById(id);
    await loadQuestions();
  } catch (err: any) {
    console.error('Erreur lors du chargement du quiz:', err);
    error.value = err.response?.data?.message || 'Erreur lors du chargement du quiz';
  } finally {
    loading.value = false;
  }
};

const loadQuestions = async () => {
  try {
    const id = Number(route.params.id);
    questions.value = await getQuestions(id);
  } catch (err: any) {
    console.error('Erreur lors du chargement des questions:', err);
  }
};

const handleQuestionAdded = async () => {
  showAddQuestionForm.value = false;
  await loadQuestions();
  if (quiz.value) {
    quiz.value = await getQuizById(quiz.value.id);
  }
};

const editQuestion = (questionId: number) => {
  if (quiz.value) {
    router.push(`/quiz/${quiz.value.id}/question/${questionId}/edit`);
  }
};

const handleDeleteQuestion = async (questionId: number) => {
  if (!quiz.value) return;

  if (confirm('Voulez-vous vraiment supprimer cette question ?')) {
    try {
      deletingQuestionId.value = questionId;
      await deleteQuestion(quiz.value.id, questionId);
      await loadQuestions();
      if (quiz.value) {
        quiz.value = await getQuizById(quiz.value.id);
      }
    } catch (err: any) {
      console.error('Erreur lors de la suppression de la question:', err);
      alert(err.response?.data?.message || 'Erreur lors de la suppression de la question');
    } finally {
      deletingQuestionId.value = null;
    }
  }
};

onMounted(() => {
  loadQuiz();
});
</script>

<style scoped>

.quiz-detail-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 2rem;
}

.quiz-header {
  margin-bottom: 2rem;
  padding-bottom: 1.5rem;
  border-bottom: 2px solid #f0f0f0;
}

.quiz-title-section {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.quiz-title {
  margin: 0;
  color: #2c3e50;
  font-size: 2rem;
  flex: 1;
}

.quiz-status {
  padding: 0.5rem 1rem;
  border-radius: 20px;
  font-size: 0.875rem;
  font-weight: 600;
  text-transform: uppercase;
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

.quiz-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 1.5rem;
  color: #6c757d;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.meta-item strong {
  color: #495057;
}

.quiz-description {
  margin-bottom: 2rem;
}

.quiz-description h2 {
  color: #2c3e50;
  font-size: 1.5rem;
  margin-bottom: 1rem;
}

.quiz-description p {
  color: #6c757d;
  line-height: 1.6;
  font-size: 1.1rem;
}

.quiz-actions {
  display: flex;
  gap: 1rem;
  justify-content: flex-end;
  padding-top: 1.5rem;
  border-top: 2px solid #f0f0f0;
}

.questions-section {
  margin-top: 2rem;
}

.questions-list {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.question-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 1.5rem;
}

.question-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
  gap: 1rem;
}

.question-header-left {
  display: flex;
  align-items: center;
  gap: 1rem;
  flex: 1;
}

.question-actions {
  display: flex;
  gap: 0.5rem;
}

.btn-action {
  background: none;
  border: none;
  cursor: pointer;
  font-size: 1.2rem;
  padding: 0.5rem;
  border-radius: 6px;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 36px;
  height: 36px;
}

.btn-action:hover:not(:disabled) {
  background-color: #f0f0f0;
  transform: scale(1.1);
}

.btn-action:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-edit:hover:not(:disabled) {
  background-color: #e3f2fd;
}

.btn-delete:hover:not(:disabled) {
  background-color: #ffebee;
}

.question-number {
  font-weight: 700;
  color: #2c3e50;
  font-size: 1.1rem;
}

.question-type-badge {
  background-color: #e9ecef;
  color: #495057;
  padding: 0.25rem 0.75rem;
  border-radius: 12px;
  font-size: 0.75rem;
  font-weight: 600;
  text-transform: uppercase;
}

.question-text {
  color: #2c3e50;
  font-size: 1.1rem;
  margin-bottom: 1rem;
  line-height: 1.6;
}

.options-list {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.option-item {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0.75rem 1rem;
  background-color: #f8f9fa;
  border-radius: 8px;
  border: 2px solid #dee2e6;
  transition: all 0.2s;
  color: #2c3e50;
  font-weight: 500;
}

.option-item.correct-option {
  background-color: #d1e7dd;
  border-color: #0f5132;
  color: #0f5132;
  font-weight: 600;
}

.option-icon {
  font-size: 1.2rem;
  font-weight: bold;
  color: #495057;
}

.correct-option .option-icon {
  color: #0f5132;
}

.empty-questions {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 3rem 2rem;
  text-align: center;
  margin-top: 2rem;
}

.empty-questions p {
  color: #6c757d;
  font-size: 1.1rem;
  margin-bottom: 1.5rem;
}

@media (max-width: 768px) {
  .quiz-detail-container {
    margin: 1rem auto;
  }

  .quiz-detail-card {
    padding: 1.5rem;
  }

  .quiz-title {
    font-size: 1.5rem;
  }

  .quiz-meta {
    flex-direction: column;
    gap: 0.75rem;
  }

  .quiz-actions {
    flex-direction: column;
  }

  .btn {
    width: 100%;
  }

  .question-card {
    padding: 1rem;
  }
}
</style>
