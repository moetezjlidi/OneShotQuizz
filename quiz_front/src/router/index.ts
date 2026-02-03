import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'home',
      component: HomeView,
      meta: { requiresAuth: false }
    },
    {
      path: '/login',
      name: 'login',
      component: () => import('../views/LoginView.vue'),
      meta: { requiresAuth: false, isAuth: true }
    },
    {
      path: '/register',
      name: 'register',
      component: () => import('../views/RegisterView.vue'),
      meta: { requiresAuth: false, isAuth:true }
    },
    {
      path: '/my-quizzes',
      name: 'my-quizzes',
      component: () => import('../views/MyQuizzesView.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/quiz/create',
      name: 'create-quiz',
      component: () => import('../views/CreateQuizView.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/quiz/:id',
      name: 'quiz-detail',
      component: () => import('../views/QuizDetailView.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/quiz/:quizId/question/:questionId/edit',
      name: 'edit-question',
      component: () => import('../views/EditQuestionView.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/profile',
      name: 'profile',
      component: () => import("../views/ProfileView.vue"),
      meta: { requiresAuth: true }
    },
    {
      path: '/quizzes',
      name: 'quizzes',
      component: () => import("../views/QuizListView.vue"),
      meta: { requiresAuth: false }
    },
    {
      path: '/quiz/:id/take',
      name: 'take-quiz',
      component: () => import('../views/TakeQuizView.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/attempts',
      name: 'attempts-history',
      component: () => import('../views/AttemptsHistoryView.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/attempts/:id',
      name: 'attempt-detail',
      component: () => import('../views/AttemptDetailView.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/:pathMatch(.*)*',
      name: 'not-found',
      component: () => import('../views/NotFoundView.vue'),
      meta: { requiresAuth: false }
    }
  ],
})

router.beforeEach((to, from, next) => {
  const isAuthenticated = !!localStorage.getItem('token')

  if (to.meta.requiresAuth && !isAuthenticated) {
    next({ name: 'login' })
  } else if(to.meta.isAuth && isAuthenticated){
    next({name: 'home'})
  } else {
    next()
  }
})

export default router
