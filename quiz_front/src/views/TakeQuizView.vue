<template>
  <div class="take-quiz-container">
    <!-- Loading State -->
    <div v-if="loading" class="loading">
      <p>Chargement du quiz...</p>
    </div>

    <!-- Error State -->
    <div v-else-if="error" class="error-message">
      <p>{{ error }}</p>
      <div class="error-actions">
        <button @click="$router.push('/attempts')" class="btn btn-validate" v-if="error.includes('already completed')">
          Voir mon historique
        </button>
        <button @click="$router.push('/quizzes')" class="btn btn-cancel">
          Retour à la liste
        </button>
      </div>
    </div>

    <!-- Quiz Content -->
    <div v-else-if="quiz && !submitted" class="quiz-content">
      <!-- Quiz Header -->
      <div class="quiz-header">
        <div class="header-top">
          <div class="header-info">
            <h1>{{ quiz.title }}</h1>
            <p v-if="quiz.description" class="quiz-description">{{ quiz.description }}</p>
            <div class="quiz-info">
              <span class="category-badge">{{ formatCategory(quiz.category) }}</span>
            </div>
          </div>

          <!-- Timer Display -->
          <div v-if="quiz.timeLimitSeconds" class="timer-display" :class="timerClass">
            <div class="timer-icon">⏱️</div>
            <div class="timer-value">{{ formattedTime }}</div>
          </div>
        </div>
      </div>

      <!-- Progress Indicator -->
      <div class="progress-section">
        <div class="progress-bar">
          <div
            class="progress-fill"
            :style="{ width: progressPercentage + '%' }"
          ></div>
        </div>
        <p class="progress-text">
          Question {{ currentQuestionIndex + 1 }} / {{ quiz.totalQuestions }}
        </p>
      </div>

      <!-- Current Question -->
      <div v-if="currentQuestion" class="question-card">
        <h2 class="question-text">{{ currentQuestion.text }}</h2>

        <!-- Options -->
        <div class="options-container">
          <div
            v-for="option in currentQuestion.options"
            :key="option.id"
            class="option-item"
            :class="{
              'selected': isOptionSelected(option.id),
              'multiple-choice': currentQuestion.type === 'MULTIPLE_CHOICE'
            }"
            @click="selectOption(option.id)"
          >
            <input
              :type="currentQuestion.type === 'TRUE_FALSE' ? 'radio' : 'checkbox'"
              :id="`option-${option.id}`"
              :checked="isOptionSelected(option.id)"
              @change="selectOption(option.id)"
            />
            <label :for="`option-${option.id}`">{{ option.text }}</label>
          </div>
        </div>
      </div>

      <!-- Navigation Buttons -->
      <div class="navigation-buttons">
        <button
          v-if="currentQuestionIndex > 0"
          @click="previousQuestion"
          class="btn btn-cancel"
        >
          ← Précédent
        </button>
        <button
          v-if="currentQuestionIndex < quiz.totalQuestions - 1"
          @click="nextQuestion"
          class="btn btn-validate"
        >
          Suivant →
        </button>
        <button
          v-else
          @click="confirmSubmit"
          class="btn btn-submit"
        >
          Terminer le quiz
        </button>
      </div>
    </div>

    <!-- Results View -->
    <div v-else-if="result" class="results-container">
      <div class="results-header">
        <h1>🎉 Quiz Terminé !</h1>
        <h2>{{ result.quizTitle }}</h2>
      </div>

      <div class="score-summary">
        <div class="score-circle">
          <div class="score-percentage">{{ result.scorePercentage }}%</div>
          <div class="score-details">
            {{ result.correctAnswers }} / {{ result.totalQuestions }}
          </div>
        </div>
        <div class="score-breakdown">
          <div class="correct">✅ {{ result.correctAnswers }} correctes</div>
          <div class="incorrect">❌ {{ result.incorrectAnswers }} incorrectes</div>
        </div>
      </div>

      <div class="upvote-section">
        <p class="upvote-prompt">Ce quiz vous a plu ?</p>
        <button
          @click="handleUpvote"
          class="upvote-button"
          :class="{ 'upvoted': hasUpvoted }"
          :disabled="upvoteLoading"
        >
          <span class="upvote-icon">{{ hasUpvoted ? '👍' : '👍🏻' }}</span>
          <span>{{ hasUpvoted ? 'Upvoté' : 'Upvote' }}</span>
        </button>
        <p v-if="upvoteMessage" class="upvote-message">{{ upvoteMessage }}</p>
      </div>

      <div class="question-results">
        <h3>Détails des réponses</h3>
        <div
          v-for="(questionResult, index) in result.questionResults"
          :key="questionResult.questionId"
          class="question-result-item"
          :class="{ 'correct': questionResult.isCorrect, 'incorrect': !questionResult.isCorrect }"
        >
          <div class="result-header">
            <span class="question-number">Question {{ index + 1 }}</span>
            <span class="result-icon">{{ questionResult.isCorrect ? '✅' : '❌' }}</span>
          </div>
          <p class="question-text-result">{{ questionResult.questionText }}</p>
          <div class="answer-info">
            <div class="selected-answer">
              <strong>Votre réponse:</strong>
              <span v-if="questionResult.selectedOptionIds.length > 0">
                {{ getOptionTexts(questionResult.questionId, questionResult.selectedOptionIds).join(', ') }}
              </span>
              <span v-else class="no-answer">Aucune réponse</span>
            </div>
            <div v-if="!questionResult.isCorrect" class="correct-answer">
              <strong>Réponse(s) correcte(s):</strong>
              {{ getOptionTexts(questionResult.questionId, questionResult.correctOptionIds).join(', ') }}
            </div>
          </div>
        </div>
      </div>

      <div class="result-actions">
        <button @click="$router.push('/quizzes')" class="btn btn-validate">
          Retour aux quiz
        </button>
      </div>
    </div>
  </div>
</template>


<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue';
import { useRoute } from 'vue-router';
import { getQuizForTaking, submitQuiz, hasUserUpvoted, toggleQuizUpvote } from '@/service/QuizService';
import type {
  QuizTakeDTO,
  QuestionAnswerDTO,
  QuizResultDTO
} from '@/types/quiz';

const route = useRoute();

const quiz = ref<QuizTakeDTO | null>(null);
const loading = ref(true);
const error = ref<string | null>(null);
const currentQuestionIndex = ref(0);
const answers = ref<Map<number, number[]>>(new Map());
const submitted = ref(false);
const result = ref<QuizResultDTO | null>(null);

const remainingTime = ref(0);
const timerInterval = ref<number | null>(null);

const hasUpvoted = ref(false);
const upvoteLoading = ref(false);
const upvoteMessage = ref('');

onMounted(async () => {
  const quizId = Number(route.params.id);
  await loadQuiz(quizId);
});

onUnmounted(() => {
  stopTimer();
});

const loadQuiz = async (quizId: number) => {
  try {
    loading.value = true;
    error.value = null;
    quiz.value = await getQuizForTaking(quizId);
    remainingTime.value = quiz.value.timeLimitSeconds;
    startTimer();
  } catch (err: unknown) {
    console.error('Error loading quiz:', err);
    error.value = (err as {response?: {data?: {message?: string}}})?.response?.data?.message || 'Impossible de charger le quiz';
  } finally {
    loading.value = false;
  }
};

const formattedTime = computed(() => {
  const minutes = Math.floor(remainingTime.value / 60);
  const seconds = remainingTime.value % 60;
  return `${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`;
});

const timerClass = computed(() => {
  if (!quiz.value) return '';
  const percentage = (remainingTime.value / quiz.value.timeLimitSeconds) * 100;
  if (percentage > 50) return 'timer-safe';
  if (percentage > 20) return 'timer-warning';
  return 'timer-danger';
});

const startTimer = () => {
  if (timerInterval.value) return;

  timerInterval.value = window.setInterval(() => {
    if (remainingTime.value > 0) {
      remainingTime.value--;
    } else {
      stopTimer();
      autoSubmitQuiz();
    }
  }, 1000);
};

const stopTimer = () => {
  if (timerInterval.value) {
    clearInterval(timerInterval.value);
    timerInterval.value = null;
  }
};

const autoSubmitQuiz = async () => {
  if (!quiz.value || submitted.value) return;

  alert('⏰ Le temps est écoulé ! Votre quiz va être soumis automatiquement.');
  await submitQuizAnswers();
};

const isOptionSelected = (optionId: number): boolean => {
  if (!currentQuestion.value) return false;
  const selectedOptions = answers.value.get(currentQuestion.value.id) || [];
  return selectedOptions.includes(optionId);
};

const selectOption = (optionId: number) => {
  if (!currentQuestion.value) return;

  const questionId = currentQuestion.value.id;
  const currentAnswers = answers.value.get(questionId) || [];

  if (currentQuestion.value.type === 'TRUE_FALSE') {
    answers.value.set(questionId, [optionId]);
  } else {
    if (currentAnswers.includes(optionId)) {
      answers.value.set(
        questionId,
        currentAnswers.filter(id => id !== optionId)
      );
    } else {
      answers.value.set(questionId, [...currentAnswers, optionId]);
    }
  }
};

const nextQuestion = () => {
  if (quiz.value && currentQuestionIndex.value < quiz.value.totalQuestions - 1) {
    currentQuestionIndex.value++;
  }
};

const previousQuestion = () => {
  if (currentQuestionIndex.value > 0) {
    currentQuestionIndex.value--;
  }
};

const confirmSubmit = () => {
  if (confirm('Êtes-vous sûr de vouloir terminer le quiz ?')) {
    submitQuizAnswers();
  }
};

const submitQuizAnswers = async () => {
  if (!quiz.value) return;

  try {
    loading.value = true;
    stopTimer();

    const answersArray: QuestionAnswerDTO[] = quiz.value.questions.map(question => ({
      questionId: question.id,
      selectedOptionIds: answers.value.get(question.id) || []
    }));

    const submission = {
      quizId: quiz.value.id,
      answers: answersArray
    };

    result.value = await submitQuiz(submission);
    submitted.value = true;

    await loadUpvoteStatus();
  } catch (err: unknown) {
    console.error('Error submitting quiz:', err);
    error.value = (err as {response?: {data?: {message?: string}}})?.response?.data?.message || 'Erreur lors de la soumission du quiz';
  } finally {
    loading.value = false;
  }
};

const loadUpvoteStatus = async () => {
  if (!quiz.value) return;

  try {
    hasUpvoted.value = await hasUserUpvoted(quiz.value.id);
  } catch (err) {
    console.error('Error loading upvote status:', err);
  }
};

const handleUpvote = async () => {
  if (!quiz.value) return;

  try {
    upvoteLoading.value = true;
    const result = await toggleQuizUpvote(quiz.value.id);
    hasUpvoted.value = result;
    upvoteMessage.value = result ? 'Merci pour votre upvote !' : 'Upvote retiré.';

    setTimeout(() => {
      upvoteMessage.value = '';
    }, 2000);
  } catch (err) {
    console.error('Error toggling upvote:', err);
    upvoteMessage.value = 'Erreur lors de la mise à jour de l\'upvote.';
  } finally {
    upvoteLoading.value = false;
  }
};

const currentQuestion = computed(() => {
  if (!quiz.value) return null;
  return quiz.value.questions[currentQuestionIndex.value];
});

const progressPercentage = computed(() => {
  if (!quiz.value) return 0;
  return ((currentQuestionIndex.value + 1) / quiz.value.totalQuestions) * 100;
});

const getOptionTexts = (questionId: number, optionIds: number[]): string[] => {
  if (!quiz.value) return [];
  const question = quiz.value.questions.find(q => q.id === questionId);
  if (!question) return [];
  return question.options
    .filter(opt => optionIds.includes(opt.id))
    .map(opt => opt.text);
};

const formatCategory = (category: string): string => {
  return category.replace(/_/g, ' ');
};
</script>

<style scoped>
.upvote-section {
  background: white;
  border-radius: 12px;
  padding: 2rem;
  margin: 2rem 0;
  box-shadow: 0 4px 12px rgba(139, 90, 43, 0.12);
  text-align: center;
  border: 2px solid #f5e6d3;
}

.upvote-prompt {
  font-size: 1.25rem;
  color: #2b1f12;
  margin-bottom: 1rem;
  font-weight: 600;
}

.upvote-button {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.75rem 2rem;
  font-size: 1.125rem;
  border: 2px solid #8b5a2b;
  background: white;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-weight: 600;
  color: #2b1f12;
}

.upvote-button:hover:not(:disabled) {
  border-color: #7a1f1f;
  background: #faf8f5;
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(122, 31, 31, 0.2);
}

.upvote-button.upvoted {
  border-color: #7a1f1f;
  background: #7a1f1f;
  color: white;
}

.upvote-button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.upvote-icon {
  font-size: 1.5rem;
}

.upvote-message {
  margin-top: 0.75rem;
  font-size: 1rem;
  color: #8b5a2b;
  font-weight: 500;
}

.take-quiz-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 2rem;
}

.loading, .error-message {
  text-align: center;
  padding: 3rem;
}

.error-message {
  color: #d32f2f;
}

.error-actions {
  display: flex;
  gap: 1rem;
  justify-content: center;
  margin-top: 1rem;
}

.quiz-header {
  margin-bottom: 2rem;
}

.quiz-header h1 {
  font-size: 2rem;
  margin-bottom: 0.5rem;
  color: #2c3e50;
}

.quiz-description {
  color: #ffffff;
  margin-bottom: 1rem;
}

.quiz-info {
  display: flex;
  gap: 1rem;
  align-items: center;
}

.category-badge {
  background: #4CAF50;
  color: white;
  padding: 0.25rem 0.75rem;
  border-radius: 12px;
  font-size: 0.875rem;
  text-transform: capitalize;
}

.time-info {
  color: #666;
  font-size: 0.875rem;
}

.progress-section {
  margin-bottom: 2rem;
}

.header-top {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 2rem;
}

.timer-display {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 1rem 1.5rem;
  border-radius: 12px;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
  min-width: 120px;
  transition: all 0.3s ease;
}

.progress-bar {
  width: 100%;
  height: 8px;
  background: #e0e0e0;
  border-radius: 4px;
  overflow: hidden;
  margin-bottom: 0.5rem;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #4CAF50, #45a049);
  transition: width 0.3s ease;
}

.progress-text {
  text-align: center;
  color: #2c3e50;
  font-size: 0.875rem;
  font-weight: 600;
}

.question-card {
  background: white;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 2rem;
  margin-bottom: 2rem;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.question-text {
  font-size: 1.5rem;
  margin-bottom: 1.5rem;
  color: #1a1a1a;
  font-weight: 600;
  line-height: 1.4;
}

.options-container {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.option-item {
  display: flex;
  align-items: center;
  padding: 1rem;
  border: 2px solid #ddd;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.option-item:hover {
  border-color: #4CAF50;
  background: #f9f9f9;
}

.option-item.selected {
  border-color: #4CAF50;
  background: #e8f5e9;
}

.option-item input {
  margin-right: 1rem;
  cursor: pointer;
}

.option-item label {
  flex: 1;
  cursor: pointer;
  font-size: 1.125rem;
  color: #2c3e50;
  font-weight: 500;
}

.navigation-buttons {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
}

.btn-submit {
  background: #2196F3;
  color: white;
}

.btn-submit:hover {
  background: #0b7dda;
}

/* Results Styles */
.results-container {
  text-align: center;
}

.results-header h1 {
  font-size: 2.5rem;
  margin-bottom: 0.5rem;
  color: #7a1f1f;
}

.results-header h2 {
  font-size: 1.5rem;
  color: #2b1f12;
  margin-bottom: 2rem;
  font-weight: 600;
}

.score-summary {
  background: white;
  border-radius: 12px;
  padding: 2rem;
  margin-bottom: 2rem;
  box-shadow: 0 4px 16px rgba(139, 90, 43, 0.15);
  border: 2px solid #f5e6d3;
}

.score-circle {
  margin-bottom: 1rem;
}

.score-percentage {
  font-size: 4rem;
  font-weight: bold;
  color: #8b5a2b;
}

.score-details {
  font-size: 1.5rem;
  color: #6b5d4f;
  margin-top: 0.5rem;
  font-weight: 600;
}

.score-breakdown {
  display: flex;
  justify-content: center;
  gap: 2rem;
  margin-top: 1.5rem;
}

.score-breakdown > div {
  font-size: 1.125rem;
  font-weight: 600;
}

.correct {
  color: #8b5a2b;
}

.incorrect {
  color: #7a1f1f;
}

.question-results {
  text-align: left;
  margin-bottom: 2rem;
}

.question-results h3 {
  font-size: 1.5rem;
  margin-bottom: 1rem;
  color: #2b1f12;
  font-weight: 700;
}

.question-result-item {
  background: white;
  border: 2px solid #e6dcc9;
  border-radius: 12px;
  padding: 1.5rem;
  margin-bottom: 1rem;
  transition: all 0.3s ease;
}

.question-result-item.correct {
  border-color: #8b5a2b;
  background: #faf8f5;
}

.question-result-item.incorrect {
  border-color: #e6a89a;
  background: #fef9f8;
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.5rem;
}

.question-number {
  font-weight: bold;
  color: #666;
}

.result-icon {
  font-size: 1.5rem;
}

.question-text-result {
  font-size: 1.125rem;
  margin-bottom: 0.5rem;
  color: #2b1f12;
  font-weight: 500;
}

.answer-info {
  margin-top: 0.5rem;
  color: #6b5d4f;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.selected-answer {
  padding: 0.5rem;
  background: #e8f4f8;
  border-radius: 4px;
  border-left: 3px solid #2196F3;
}

.selected-answer .no-answer {
  color: #999;
  font-style: italic;
}

.correct-answer {
  padding: 0.5rem;
  background: #fdf6ec;
  border-radius: 4px;
  border-left: 3px solid #8b5a2b;
}

.result-actions {
  display: flex;
  justify-content: center;
  gap: 1rem;
  margin-top: 2rem;
}

</style>
