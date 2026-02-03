<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { isAuthenticated, logout as authLogout } from '@/service/authenticationService.ts'
import '@/assets/navbar.css'

const router = useRouter()
const isAuth = ref(false)
const username = ref('')
const dropdownOpen = ref(false)


const checkAuth = () => {
  username.value = localStorage.getItem('username') || ''
  isAuth.value = isAuthenticated()
}

onMounted(() => {
  checkAuth()
  window.addEventListener('auth-changed', checkAuth)
})

onUnmounted(() => {
  window.removeEventListener('auth-changed', checkAuth)
})

const toggleDropdown = () => {
  dropdownOpen.value = !dropdownOpen.value
}

const goToProfile = () => {
  dropdownOpen.value = false
  router.push('/profile')
}

const goToHistory = () => {
  dropdownOpen.value = false
  router.push('/attempts')
}

const logout = () => {
  dropdownOpen.value = false
  authLogout()
  router.push('/')
}


</script>

<template>
  <nav class="navbar">
    <div class="navbar-container">
      <!-- Brand -->
      <div class="navbar-brand">
        <router-link to="/">
          <img src="@/assets/logo.svg" alt="One Shot Quiz" class="logo" />
        </router-link>
      </div>

      <!-- Main navigation -->
      <ul class="navbar-menu">
        <li><router-link to="/">Accueil</router-link></li>
        <li><router-link to="/quizzes">Quiz</router-link></li>
        <li v-if="isAuth"><router-link to="/my-quizzes">Mes Quiz</router-link></li>
      </ul>

      <!-- Auth / Profile -->
      <div class="navbar-auth">
        <template v-if="isAuth">
          <div class="profile-dropdown">
            <button class="btn-profile" @click="toggleDropdown">
              <span class="profile-badge">{{ username.charAt(0).toUpperCase() }}</span>
              <span class="profile-name">{{ username }}</span>
              <span class="dropdown-arrow">▾</span>
            </button>

            <div v-if="dropdownOpen" class="dropdown-menu">
              <button @click="goToHistory">📊 Mon profil</button>
              <button @click="goToProfile">⚙️ Mes réglages </button>
              <hr />
              <button @click="logout" class="danger">🚪 Déconnexion</button>
            </div>
          </div>
        </template>

        <template v-else>
          <router-link to="/login" class="btn-login">Connexion</router-link>
          <router-link to="/register" class="btn-register">Inscription</router-link>
        </template>
      </div>
    </div>
  </nav>
</template>


