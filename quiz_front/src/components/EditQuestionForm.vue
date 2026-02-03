<template>
  <div class="edit-question-container">
    <div class="card">
      <h2 class="section-title">Modifier la question</h2>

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
            {{ loading ? 'Modification en cours...' : 'Enregistrer les modifications' }}
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { updateQuestion } from '@/service/QuizService';
import { QuestionType, type CreateQuestionRequest, type OptionRequest, type QuestionResponse } from '@/types/quiz';

const props = defineProps<{
  quizId: number;
  question: QuestionResponse;
}>();

const emit = defineEmits<{
  questionUpdated: [];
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

onMounted(() => {
  formData.text = props.question.text;
  formData.type = props.question.type;

  if (props.question.type === QuestionType.TRUE_FALSE) {
    const trueOption = props.question.options.find((opt: any) => opt.text === 'Vrai');
    trueFalseAnswer.value = trueOption?.isCorrect ? 'true' : 'false';
  } else {
    formData.options = props.question.options.map((opt: any) => ({
      text: opt.text,
      isCorrect: opt.isCorrect
    }));
  }
});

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

    let options: OptionRequest[] = [];

    if (formData.type === QuestionType.TRUE_FALSE) {
      options = [
        { text: 'Vrai', isCorrect: trueFalseAnswer.value === 'true' },
        { text: 'Faux', isCorrect: trueFalseAnswer.value === 'false' }
      ];
    } else {
      options = formData.options.filter((opt: any) => opt.text.trim() !== '');

      const hasCorrectAnswer = options.some((opt: any) => opt.isCorrect);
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

    await updateQuestion(props.quizId, props.question.id, questionData);
    emit('questionUpdated');

  } catch (err: any) {
    console.error('Erreur lors de la modification de la question:', err);
    error.value = err.response?.data?.message || 'Erreur lors de la modification de la question';
  } finally {
    loading.value = false;
  }
};

const cancel = () => {
  emit('cancel');
};
</script>

<style scoped>
.edit-question-container {
  margin-top: 2rem;
}

.card {
  background: #ffffff;
  border-left: 5px solid #667eea;
}

.section-title {
  margin: 0 0 2rem 0;
  font-size: 1.75rem;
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

.form-select {
  background-color: #f7fafc;
  border: 2px solid #e2e8f0;
  color: #4a5568;
  font-size: 1rem;
  opacity: 0.8;
  cursor: not-allowed;
}

.form-textarea {
  min-height: 120px;
  line-height: 1.8;
  resize: vertical;
  font-size: 1.05rem;
  color: #1a202c;
}

.form-hint {
  color: #718096;
  font-size: 0.95rem;
  margin-top: 0.5rem;
  font-weight: 500;
}


.btn-remove {
  background: #e53e3e;
  color: white;
  border: none;
  border-radius: 8px;
  width: 36px;
  height: 36px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  font-size: 1.2rem;
  font-weight: bold;
  transition: all 0.2s;
}

.btn-remove:hover {
  background: #c53030;
}

.btn-add-option {
  align-self: flex-start;
  margin-top: 0.5rem;
  font-size: 1rem;
  font-weight: 600;
  background: white !important;
  border: 2px solid #667eea !important;
  color: #667eea !important;
  padding: 0.875rem 1.5rem !important;
}

.btn-add-option:hover:not(:disabled) {
  background: #667eea !important;
  color: white !important;
}

/* Actions */
.form-actions {
  display: flex;
  gap: 1rem;
  justify-content: flex-end;
  padding-top: 2rem;
  border-top: 3px solid #e9ecef;
  margin-top: 1.5rem;
}

.form-actions .btn {
  min-width: 160px;
  font-size: 1.05rem;
  padding: 1rem 1.75rem;
  font-weight: 700;
}

@media (max-width: 768px) {
  .card {
    padding: 1.5rem;
  }

  .section-title {
    font-size: 1.5rem;
  }

  .radio-group {
    grid-template-columns: 1fr;
  }

  .form-actions {
    flex-direction: column-reverse;
  }

  .form-actions .btn {
    width: 100%;
    min-width: unset;
  }
}
</style>
