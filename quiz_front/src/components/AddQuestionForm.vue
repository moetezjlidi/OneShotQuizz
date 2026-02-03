<template>
  <div class="add-question-container">
    <div class="add-question-card">
      <h2 class="section-title">Ajouter une question</h2>

      <form @submit.prevent="handleSubmit" class="question-form">
        <div class="form-group">
          <label for="questionType" class="form-label">Type de question *</label>
          <select
            id="questionType"
            v-model="formData.type"
            class="form-select"
            @change="handleTypeChange"
            required
          >
            <option value="">Sélectionnez un type</option>
            <option :value="QuestionType.TRUE_FALSE">Vrai / Faux</option>
            <option :value="QuestionType.MULTIPLE_CHOICE">Choix multiples</option>
          </select>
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
            class="btn btn-cancel btn-add-option"
          >
            + Ajouter une option
          </button>
          <p class="form-hint">Cochez les cases pour indiquer les bonnes réponses</p>
        </div>

        <div v-if="error" class="error-message">
          {{ error }}
        </div>

        <div class="form-actions">
          <button
            type="button"
            @click="cancel"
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
            {{ loading ? 'Ajout en cours...' : 'Ajouter la question' }}
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue';
import { addQuestion } from '@/service/QuizService';
import { QuestionType, type CreateQuestionRequest, type OptionRequest } from '@/types/quiz';

const props = defineProps<{
  quizId: number;
}>();

const emit = defineEmits<{
  questionAdded: [];
  cancel: [];
}>();

const formData = reactive<CreateQuestionRequest>({
  text: '',
  type: '' as QuestionType,
  options: []
});

const trueFalseAnswer = ref<'true' | 'false'>('');
const loading = ref(false);
const error = ref('');

const handleTypeChange = () => {
  // Réinitialiser les options selon le type
  if (formData.type === QuestionType.TRUE_FALSE) {
    formData.options = [];
    trueFalseAnswer.value = '';
  } else if (formData.type === QuestionType.MULTIPLE_CHOICE) {
    formData.options = [
      { text: '', isCorrect: false },
      { text: '', isCorrect: false }
    ];
  }
};

const addOption = () => {
  if (formData.options.length < 6) {
    formData.options.push({ text: '', isCorrect: false });
  }
};

const removeOption = (index: number) => {
  formData.options.splice(index, 1);
};

const handleSubmit = async () => {
  try {
    loading.value = true;
    error.value = '';

    // Préparer les options selon le type
    let options: OptionRequest[] = [];

    if (formData.type === QuestionType.TRUE_FALSE) {
      options = [
        { text: 'Vrai', isCorrect: trueFalseAnswer.value === 'true' },
        { text: 'Faux', isCorrect: trueFalseAnswer.value === 'false' }
      ];
    } else {
      options = formData.options.filter(opt => opt.text.trim() !== '');

      // Vérifier qu'il y a au moins une bonne réponse
      const hasCorrectAnswer = options.some(opt => opt.isCorrect);
      if (!hasCorrectAnswer) {
        error.value = 'Vous devez sélectionner au moins une bonne réponse';
        return;
      }
    }

    const questionData: CreateQuestionRequest = {
      text: formData.text,
      type: formData.type,
      options: options
    };

    await addQuestion(props.quizId, questionData);
    emit('questionAdded');

    // Réinitialiser le formulaire
    formData.text = '';
    formData.type = '' as QuestionType;
    formData.options = [];
    trueFalseAnswer.value = '';

  } catch (err: any) {
    console.error('Erreur lors de l\'ajout de la question:', err);
    error.value = err.response?.data?.message || 'Erreur lors de l\'ajout de la question';
  } finally {
    loading.value = false;
  }
};

const cancel = () => {
  emit('cancel');
};
</script>

<style scoped>
.add-question-container {
  margin-top: 2rem;
}

.add-question-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 2rem;
}

.section-title {
  margin: 0 0 1.5rem 0;
}

.question-form {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.option-input {
  flex: 1;
}

.form-textarea {
  min-height: 80px;
}

.btn-remove {
  background: #dc3545;
  color: white;
  border: none;
  border-radius: 50%;
  width: 28px;
  height: 28px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transition: background-color 0.2s;
}

.btn-remove:hover {
  background: #c82333;
}

.btn-add-option {
  align-self: flex-start;
  margin-top: 0.5rem;
}

.form-hint {
  color: #6c757d;
  font-size: 0.875rem;
  margin: 0.5rem 0 0 0;
}

.form-actions {
  display: flex;
  gap: 1rem;
  justify-content: flex-end;
  padding-top: 1rem;
  border-top: 2px solid #f0f0f0;
}

@media (max-width: 768px) {
  .add-question-card {
    padding: 1.5rem;
  }

  .form-actions {
    flex-direction: column;
  }

  .btn {
    width: 100%;
  }
}
</style>
