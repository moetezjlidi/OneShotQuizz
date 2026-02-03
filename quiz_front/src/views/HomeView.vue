<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue';
import { isAuthenticated } from "@/service/authenticationService.ts";
import { getQuizzesByCategory } from '@/service/QuizService';
import type { QuizResponse, PageResponse } from '@/types/quiz';
import {  getCategoryLabel } from "@/utils/quizUtils.ts"
import { useRouter } from 'vue-router'
import css from '../assets/main.css';

const isAuth = ref(false);
const topQuizzes = ref<QuizResponse[]>([]);
const currentIndex = ref(0);
const carouselInterval = ref<number | null>(null);

const router = useRouter();
// Check authentication
const checkAuth = () => {
  isAuth.value = isAuthenticated();
};


const startQuiz = (quizId: number) => {
  if (isAuth.value) {
    router.push(`/quiz/${quizId}/take`);
  } else {
    router.push('/login'); // redirection si non connecté
  }
};


// Load top 4 upvoted quizzes
const loadTopQuizzes = async () => {
  try {
    const page: PageResponse<QuizResponse> = await getQuizzesByCategory(undefined, 0, 12);
    topQuizzes.value = page.content
      .sort((a, b) => b.upvoteCount - a.upvoteCount)
      .slice(0, 4);
  } catch (err) {
    console.error('Erreur lors du chargement des top quizzes:', err);
  }
};

// Carousel rotation
const nextSlide = () => {
  currentIndex.value = (currentIndex.value + 1) % topQuizzes.value.length;
};
const prevSlide = () => {
  currentIndex.value = (currentIndex.value - 1 + topQuizzes.value.length) % topQuizzes.value.length;
};

onMounted(() => {
  checkAuth();
  loadTopQuizzes();
  carouselInterval.value = setInterval(nextSlide, 4000); // change slide every 4s
});

onUnmounted(() => {
  if (carouselInterval.value) clearInterval(carouselInterval.value);
});
</script>

<template>
  <div class="landing">
    <!-- Hero Section -->
    <div class="hero">
      <h1>OneShot-Quiz</h1>
      <p>Testez vos connaissances avec nos quiz interactifs</p>
    </div>

    <!-- Wrap-Around Carousel -->
    <div v-if="topQuizzes.length" class="carousel-container">
      <h2>🔥 Top Quiz Upvotés</h2>
      <div class="carousel-wrapper">
        <div class="carousel-track" :style="{ transform: `translateX(-${currentIndex * 100}%)` }">
          <div class="carousel-item" v-for="quiz in topQuizzes" :key="quiz.id">
            <h3>{{ quiz.title }}</h3>
            <p>{{ quiz.description }}</p>
            <span>👍 {{ quiz.upvoteCount }} upvote{{ quiz.upvoteCount > 1 ? 's' : '' }}</span>
            <span>📁 {{ getCategoryLabel(quiz.category) }}</span>
            <span>❓ {{ quiz.questionCount }} question{{ quiz.questionCount > 1 ? 's' : '' }}</span>
            <div class="carousel-item-actions">
    <!-- Déjà passé -->
    <button
      v-if="isAuth && quiz.hasUserAttempted"
      class="btn-already-attempted"
      disabled
    >
      ✅ Déjà passé
    </button>

    <!-- Commencer si connecté et pas encore passé -->
    <button
      v-else-if="isAuth && !quiz.hasUserAttempted"
      class="btn-start-quiz"
      @click="startQuiz(quiz.id)"
    >
      🎯 Commencer
    </button>

    <!-- Pas connecté -->
    <button
      v-else
      class="btn-login-quiz"
      @click="startQuiz(quiz)"
    >
      🔒 Connectez-vous pour passer ce quiz
    </button>
          </div>
        </div>
      </div>
      <div class="carousel-controls">
        <button @click="prevSlide">◀</button>
        <button @click="nextSlide">▶</button>
      </div>
    </div>
  </div>
</div>
   
</template>

<style scoped>
  @import '@/assets/btnQuizz.css'; 
  
/* Landing Page */
.landing {
  width: 100%;
  margin: 0;
  padding: 0;
  background: #faf8f5;
}

/* Hero Section */
.hero {
  text-align: center;
  color: #2b1f12;
  background: linear-gradient(135deg, #fdf6ec 0%, #f7e6d3 50%, #f5d4b8 100%);
  padding: 3rem 2rem;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
}

.hero h1 {
  font-size: 2.5rem;
  margin-bottom: 0.5rem;
}

.hero p {
  font-size: 1.1rem;
  margin-bottom: 0;
}
/* Carousel */
.carousel-container {
  max-width: 500px;
  margin: 2rem auto;
  text-align: center;
}

.carousel-wrapper {
  overflow: hidden;
  width: 100%;
  margin-top: 1rem;
  position: relative;
}

.carousel-track {
  display: flex;
  transition: transform 0.5s ease-in-out;
}

/* Adjusted width */
.carousel-item {
  flex: 0 0 80%; /* Each item will take 80% of the carousel width */
  margin: 0 10%; /* Center item with 10% margin on each side */
  padding: 1.5rem;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  display: flex;
  flex-direction: column;
  gap: 1rem;
  cursor: pointer;
  transition: all 0.2s;
}

.carousel-item h3 {
  margin: 0;
  color: #2c3e50;
  font-size: 1.25rem;
  line-height: 1.4;
}

.carousel-item p {
  color: #6c757d;
  line-height: 1.6;
  margin: 0;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.carousel-item span {
  display: block;
  align-items: center;
  gap: 0.25rem;
  color: #6c757d;
  font-size: 0.875rem;
}

.carousel-item .btn-start-quiz {
  margin-top: auto;
  display: block;
  padding: 0.5rem;
  text-align: center;
  background: #8b5a2b;
  color: white;
  border-radius: 6px;
  font-weight: 600;
  text-decoration: none;
}

.carousel-item .btn-start-quiz:hover {
  background: #7a1f1f;
}

.carousel-controls {
  margin-top: 0.5rem;
  display: flex;
  justify-content: center;
  gap: 1rem;
}

.carousel-controls button {
  background: #8b5a2b;
  color: white;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 6px;
  cursor: pointer;
}

.carousel-controls button:hover {
  background: #7a1f1f;
}

</style>
