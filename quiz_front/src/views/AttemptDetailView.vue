<template>
  <div class="attempt-detail-container">
    <div v-if="loading" class="loading">
      <p>Chargement des détails...</p>
    </div>

    <div v-else-if="error" class="error-message">
      <p>{{ error }}</p>
      <button @click="$router.push('/attempts')" class="btn btn-cancel">
        Retour à l'historique
      </button>
    </div>

    <div v-else-if="attempt" class="attempt-content">
      <div class="header">
        <button @click="$router.push('/attempts')" class="btn-back">
          ← Retour
        </button>
        <h1>{{ attempt.quizTitle }}</h1>
      </div>

      <div class="score-summary">
        <div class="score-circle">
          <div class="score-percentage">{{ Math.round(attempt.scorePercentage) }}%</div>
          <div class="score-details">
            {{ attempt.correctAnswers }} / {{ attempt.totalQuestions }}
          </div>
        </div>
        <div class="score-breakdown">
          <div class="correct">✅ {{ attempt.correctAnswers }} correctes</div>
          <div class="incorrect">❌ {{ attempt.incorrectAnswers }} incorrectes</div>
        </div>
      </div>

      <div class="metadata">
        <div class="meta-item">
          <span class="label">Date:</span>
          <span class="value">{{ formatDate(attempt.completedAt) }}</span>
        </div>
        <div class="meta-item">
          <span class="label">Durée:</span>
          <span class="value">{{ calculateDuration(attempt.startedAt, attempt.completedAt) }}</span>
        </div>
      </div>

      <div class="questions-results">
        <h2>Détails des réponses</h2>
        <div
          v-for="(questionResult, index) in attempt.questionResults"
          :key="questionResult.questionId"
          class="question-result-item"
          :class="{ 'correct': questionResult.isCorrect, 'incorrect': !questionResult.isCorrect }"
        >
          <div class="result-header">
            <span class="question-number">Question {{ index + 1 }}</span>
            <span class="question-score"> {{questionResult.scorePercentage}}%</span>
            <span class="result-icon">{{ questionResult.isCorrect ? '✅' : '❌' }}</span>
          </div>
          <p class="question-text-result">{{ questionResult.questionText }}</p>

          <div class="answer-info">
            <div class="selected-answer">
              <strong>Votre réponse:</strong>
              <span v-if="questionResult.selectedOptionIds.length > 0">
                {{ getOptionTextsFromIds(questionResult, questionResult.selectedOptionIds).join(', ') }}
              </span>
              <span v-else class="no-answer">Aucune réponse</span>
            </div>

            <div v-if="!questionResult.isCorrect" class="correct-answer">
              <strong>Réponse(s) correcte(s):</strong>
              {{ getOptionTextsFromIds(questionResult, questionResult.correctOptionIds).join(', ') }}
            </div>
          </div>
        </div>
      </div>

      <div class="actions">
        <button @click="$router.push('/attempts')" class="btn btn-validate">
          Retour à l'historique
        </button>
        <button @click="$router.push('/quizzes')" class="btn btn-cancel">
          Découvrir d'autres quiz
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import {ref, onMounted} from 'vue';
import {useRoute, useRouter} from 'vue-router';
import { getAttemptDetail } from '@/service/QuizService';
import type { AttemptDetailDTO, QuestionResultDTO } from '@/types/quiz';

const router = useRouter();
const route = useRoute();

const attempt = ref<AttemptDetailDTO | null>(null);
const loading = ref(true);
const error = ref<string | null>(null);
const questionResults = ref<QuestionResultDTO[]>([]);

const getOptionTextsFromIds = (
  questionResult: QuestionResultDTO,
  optionIds: number[]
): string[] => {
  return questionResult.options
    .filter(o => optionIds.includes(o.id))
    .map(o => o.text);
};

onMounted(async () => {
  const attemptId = Number(route.params.id);
  await loadAttemptDetail(attemptId);
});

const loadAttemptDetail = async (attemptId: number) => {
  try {
    loading.value = true;
    error.value = null;
    attempt.value = await getAttemptDetail(attemptId);
    questionResults.value = attempt.value?.questionResults;
  } catch (err: unknown) {
    console.error('Error loading attempt detail:', err);
    error.value = (err as {response?: {data?: {message?: string}}})?.response?.data?.message ||
                   'Impossible de charger les détails de la tentative';
    await router.push('/')
  } finally {
    loading.value = false;
  }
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

const calculateDuration = (startedAt: string, completedAt: string): string => {
  const start = new Date(startedAt);
  const end = new Date(completedAt);
  const diffMs = end.getTime() - start.getTime();
  const diffMins = Math.floor(diffMs / 60000);
  const diffSecs = Math.floor((diffMs % 60000) / 1000);

  if (diffMins > 0) {
    return `${diffMins} min ${diffSecs} sec`;
  }
  return `${diffSecs} sec`;
};
</script>

<style scoped>
.attempt-detail-container {
  max-width: 900px;
  margin: 0 auto;
  padding: 2rem;
}

.header {
  margin-bottom: 2rem;
}

.btn-back {
  background: none;
  border: none;
  color: #007bff;
  font-size: 1rem;
  cursor: pointer;
  padding: 0.5rem 1rem;
  margin-bottom: 1rem;
  transition: color 0.3s ease;
}

.btn-back:hover {
  color: #0056b3;
  text-decoration: underline;
}

.header h1 {
  font-size: 2rem;
  color: #2c3e50;
  margin: 0;
}

.score-summary {
  display: flex;
  align-items: center;
  gap: 3rem;
  padding: 2rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  color: white;
  margin-bottom: 2rem;
}

.score-circle {
  text-align: center;
}

.score-percentage {
  font-size: 3rem;
  font-weight: bold;
}

.score-details {
  font-size: 1.2rem;
  opacity: 0.9;
}

.score-breakdown {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  font-size: 1.1rem;
}

.metadata {
  display: flex;
  gap: 3rem;
  padding: 1.5rem;
  background-color: #f8f9fa;
  border-radius: 8px;
  margin-bottom: 2rem;
}

.meta-item {
  display: flex;
  gap: 0.5rem;
}

.label {
  font-weight: bold;
  color: #6c757d;
}

.value {
  color: #2c3e50;
}

.questions-results {
  margin-bottom: 2rem;
}

.questions-results h2 {
  font-size: 1.5rem;
  color: #2c3e50;
  margin-bottom: 1.5rem;
}

.question-result-item {
  background: white;
  border-radius: 8px;
  padding: 1.5rem;
  margin-bottom: 1rem;
  border-left: 4px solid;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.question-result-item.correct {
  border-left-color: #28a745;
  background-color: #f8fff9;
}

.question-result-item.incorrect {
  border-left-color: #dc3545;
  background-color: #fff8f8;
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.question-number {
  font-weight: bold;
  color: #6c757d;
}

.result-icon {
  font-size: 1.5rem;
}

.question-text-result {
  font-size: 1.1rem;
  color: #2c3e50;
  margin-bottom: 1rem;
}

.answer-info {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
  padding-top: 1rem;
  border-top: 1px solid #bccbda;
}
.selected-answer{
  font-size: 0.95rem;
  color: #7c448d;
}

.selected-answer, .correct-answer {
  font-size: 0.95rem;
}

.selected-answer strong, .correct-answer strong {
  color: #495057;
  display: block;
  margin-bottom: 0.25rem;
}

.no-answer {
  color: #dc3545;
  font-style: italic;
}

.correct-answer {
  color: #28a745;
}

.actions {
  display: flex;
  gap: 1rem;
  justify-content: center;
  margin-top: 2rem;
}

.btn-cancel {
  background-color: #6c757d;
  color: white;
}

.btn-cancel:hover {
  background-color: #545b62;
}
</style>
