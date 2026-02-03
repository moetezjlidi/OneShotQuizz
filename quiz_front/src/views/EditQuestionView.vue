<template>
  <div class="edit-question-view">
    <div v-if="loading" class="loading">
      Chargement...
    </div>

    <div v-else-if="error" class="error-message">
      {{ error }}
    </div>

    <div v-else-if="quiz && question" class="content">
      <div class="quiz-info-card">
        <h1>{{ quiz.title }}</h1>
        <div class="quiz-meta">
          <span class="meta-item">
            <strong>Question:</strong> {{ getQuestionNumber() }} sur {{ totalQuestions }}
          </span>
          <span class="meta-item">
            <strong>Type:</strong> {{ getQuestionTypeLabel(question.type) }}
          </span>
        </div>
      </div>

      <div class="edit-form-card">
        <h2>Modifier la question</h2>

        <form @submit.prevent="handleSubmit" class="question-form">
          <div class="form-group">
            <label for="questionType" class="form-label">Type de question</label>
            <select
              id="questionType"
              v-model="formData.type"
              class="form-select"
              disabled
            >
              <option :value="QuestionType.TRUE_FALSE">Vrai / Faux</option>
              <option :value="QuestionType.MULTIPLE_CHOICE">Choix multiples</option>
            </select>
            <p class="form-hint">Le type de question ne peut pas être modifié</p>
          </div>

          <div class="form-group">
            <label for="questionText" class="form-label">Question *</label>
            <textarea
              id="questionText"
              v-model="formData.text"
              class="form-textarea"
              placeholder="Entrez votre question..."
              rows="3"
              required
            ></textarea>
          </div>

          <div v-if="formData.type === QuestionType.TRUE_FALSE" class="form-group">
            <label class="form-label">Réponse correcte *</label>
            <div class="radio-group">
              <label class="radio-label">
                <input
                  type="radio"
                  v-model="trueFalseAnswer"
                  value="true"
                  required
                />
                <span>Vrai</span>
              </label>
              <label class="radio-label">
                <input
                  type="radio"
                  v-model="trueFalseAnswer"
                  value="false"
                  required
                />
                <span>Faux</span>
              </label>
            </div>
          </div>

          <div v-if="formData.type === QuestionType.MULTIPLE_CHOICE" class="form-group">
            <label class="form-label">Options de réponse *</label>

            <div
              v-for="(option, index) in formData.options"
              :key="index"
              class="option-row"
            >
              <input
                type="checkbox"
                v-model="option.isCorrect"
                class="option-checkbox"
                :id="`option-${index}`"
              />
              <input
                type="text"
                v-model="option.text"
                class="option-input"
                :placeholder="`Option ${index + 1}`"
                required
              />
              <button
                v-if="formData.options.length > 2"
                type="button"
                @click="removeOption(index)"
                class="btn-remove"
              >
                ✕
              </button>
            </div>

            <button
              type="button"
              @click="addOption"
              class="btn btn-validate btn-add-option"
            >
              + Ajouter une option
            </button>
            <p class="form-hint">Cochez les cases pour indiquer les bonnes réponses</p>
          </div>

          <div v-if="submitError" class="error-message">
            {{ submitError }}
          </div>

          <div class="form-actions">
            <button
              type="button"
              @click="navigateBack"
              class="btn btn-cancel"
              :disabled="submitting"
            >
              Annuler
            </button>
            <button
              type="submit"
              class="btn btn-validate"
              :disabled="submitting"
            >
              {{ submitting ? 'Enregistrement...' : 'Enregistrer les modifications' }}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { getQuizById, getQuestions, updateQuestion } from '@/service/QuizService';
import { QuestionType, type CreateQuestionRequest, type OptionRequest, type OptionResponse, type QuizResponse, type QuestionResponse } from '@/types/quiz';
import { getQuestionTypeLabel } from '@/utils/quizUtils';

const router = useRouter();
const route = useRoute();

const quiz = ref<QuizResponse | null>(null);
const question = ref<QuestionResponse | null>(null);
const allQuestions = ref<QuestionResponse[]>([]);
const totalQuestions = ref(0);
const loading = ref(true);
const error = ref('');
const submitting = ref(false);
const submitError = ref('');

const formData = reactive<CreateQuestionRequest>({
  text: '',
  type: '' as QuestionType,
  options: []
});

const trueFalseAnswer = ref<'true' | 'false'>('true');

const MAX_OPTIONS = 6;

const validateRouteParams = (): { quizId: number; questionId: number } | null => {
  const quizId = Number(route.params.quizId);
  const questionId = Number(route.params.questionId);

  if (isNaN(quizId) || isNaN(questionId)) {
    error.value = 'ID invalide';
    return null;
  }

  return { quizId, questionId };
};

const findQuestionById = (questionId: number): QuestionResponse | null => {
  const foundQuestion = allQuestions.value.find(q => q.id === questionId);

  if (!foundQuestion) {
    error.value = 'Question non trouvée';
    return null;
  }

  return foundQuestion;
};

const verifyUserAuthorization = (): boolean => {
  const username = localStorage.getItem('username');
  if (username !== quiz.value?.creatorUsername) {
    error.value = 'Vous n\'êtes pas autorisé à modifier cette question';
    return false;
  }
  return true;
};

const loadData = async () => {
  try {
    loading.value = true;
    error.value = '';

    const params = validateRouteParams();
    if (!params) return;

    const { quizId, questionId } = params;

    [quiz.value, allQuestions.value] = await Promise.all([
      getQuizById(quizId),
      getQuestions(quizId)
    ]);

    totalQuestions.value = allQuestions.value.length;

    question.value = findQuestionById(questionId);
    if (!question.value) return;

    if (!verifyUserAuthorization()) return;

    initializeForm();

  } catch (err: unknown) {
    console.error('Erreur lors du chargement:', err);
    const errorMessage = (err as { response?: { data?: { message?: string } } })?.response?.data?.message;
    error.value = errorMessage || 'Erreur lors du chargement des données';
  } finally {
    loading.value = false;
  }
};

const initializeForm = () => {
  if (!question.value) return;

  formData.text = question.value.text;
  formData.type = question.value.type;

  if (question.value.type === QuestionType.TRUE_FALSE) {
    const trueOption = question.value.options.find((opt: OptionResponse) => opt.text === 'Vrai');
    trueFalseAnswer.value = trueOption?.isCorrect ? 'true' : 'false';
  } else {
    formData.options = question.value.options.map((opt: OptionResponse): OptionRequest => ({
      text: opt.text,
      isCorrect: opt.isCorrect
    }));
  }
};

const addOption = () => {
  if (formData.options.length < MAX_OPTIONS) {
    formData.options.push({ text: '', isCorrect: false });
  }
};

const removeOption = (index: number) => {
  formData.options.splice(index, 1);
};

const buildTrueFalseOptions = (): OptionRequest[] => {
  return [
    { text: 'Vrai', isCorrect: trueFalseAnswer.value === 'true' },
    { text: 'Faux', isCorrect: trueFalseAnswer.value === 'false' }
  ];
};

const buildMultipleChoiceOptions = (): OptionRequest[] | null => {
  const options = formData.options.filter((opt: OptionRequest) => opt.text.trim() !== '');

  const hasCorrectAnswer = options.some((opt: OptionRequest) => opt.isCorrect);
  if (!hasCorrectAnswer) {
    submitError.value = 'Vous devez sélectionner au moins une bonne réponse';
    return null;
  }

  return options;
};

const buildQuestionOptions = (): OptionRequest[] | null => {
  if (formData.type === QuestionType.TRUE_FALSE) {
    return buildTrueFalseOptions();
  }
  return buildMultipleChoiceOptions();
};

const handleSubmit = async () => {
  if (!quiz.value || !question.value) return;

  try {
    submitting.value = true;
    submitError.value = '';

    const options = buildQuestionOptions();
    if (!options) return;

    const questionData: CreateQuestionRequest = {
      text: formData.text,
      type: formData.type,
      options: options
    };

    await updateQuestion(quiz.value.id, question.value.id, questionData);

    router.push(`/quiz/${quiz.value.id}`);

  } catch (err: unknown) {
    console.error('Erreur lors de la modification:', err);
    const errorMessage = (err as { response?: { data?: { message?: string } } })?.response?.data?.message;
    submitError.value = errorMessage || 'Erreur lors de la modification de la question';
  } finally {
    submitting.value = false;
  }
};

const navigateBack = () => {
  if (quiz.value) {
    router.push(`/quiz/${quiz.value.id}`);
  } else {
    router.push('/my-quizzes');
  }
};

const getQuestionNumber = () => {
  if (!question.value || !allQuestions.value.length) return 0;
  return allQuestions.value.findIndex(q => q.id === question.value!.id) + 1;
};

onMounted(() => {
  loadData();
});
</script>

<style scoped>
.edit-question-view {
  max-width: 900px;
  margin: 2rem auto;
  padding: 0 1rem;
}

.content {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.quiz-info-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 1.5rem;
  border-left: 5px solid #667eea;
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.quiz-info-card h1 {
  margin: 0;
  font-size: 1.75rem;
  font-weight: 700;
  color: #2c3e50;
}

.quiz-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 1.5rem;
  color: #6c757d;
  font-size: 0.95rem;
}

.meta-item strong {
  color: #495057;
}

.edit-form-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 2rem;
}

.edit-form-card h2 {
  margin: 0 0 2rem 0;
  font-size: 1.5rem;
  font-weight: 700;
  color: #1a202c;
  padding-bottom: 1rem;
  border-bottom: 3px solid #e9ecef;
}

.question-form {
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.form-group {
  margin-bottom: 0;
}

.form-label {
  display: block;
  font-size: 1.1rem;
  font-weight: 700;
  color: #2d3748;
  margin-bottom: 0.75rem;
}

.form-hint {
  color: #718096;
  font-size: 0.95rem;
  margin-top: 0.5rem;
  font-weight: 500;
}

.btn-add-option {
  align-self: flex-start;
  margin-top: 0.5rem;
  font-size: 1rem;
  font-weight: 600;
}

.form-actions {
  display: flex;
  gap: 1rem;
  justify-content: flex-end;
  padding-top: 2rem;
  border-top: 3px solid #e9ecef;
  margin-top: 1.5rem;
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

@media (max-width: 768px) {
  .edit-question-view {
    padding: 0 0.5rem;
  }

  .quiz-info-card,
  .edit-form-card {
    padding: 1.5rem;
  }

  .radio-group {
    grid-template-columns: 1fr;
  }

  .form-actions {
    flex-direction: column-reverse;
  }

}
</style>
