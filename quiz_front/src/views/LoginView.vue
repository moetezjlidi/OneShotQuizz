<script setup lang="ts">
import { useRouter } from 'vue-router'
import { login } from '../service/authenticationService.ts'
import { useAuthForm } from '../service/useAuthForm.ts'

const router = useRouter()
const {
  username,
  password,
  errorMessage,
  usernameError,
  passwordError,
  validateForm,
  resetErrors,
} = useAuthForm()

const handleLogin = async () => {
  resetErrors()
  if (!validateForm()) return

  try {
    await login({ username: username.value, password: password.value })
    await router.push('/')
  } catch (error: any) {
    errorMessage.value =
      error.response?.data?.message || 'Identifiants incorrects. Veuillez réessayer.'
  }
}
</script>


<template>
  <div class="auth-page">
    <div class="auth-container">
      <h1 class="auth-h1">Connexion</h1>

      <div v-if="errorMessage" class="alert alert-error">
        {{ errorMessage }}
      </div>

      <form @submit.prevent="handleLogin">
        <div class="form-group">
          <input
            v-model="username"
            type="text"
            placeholder="Nom d'utilisateur"
            :class="{ 'input-error': usernameError }"
            @keydown.space.prevent
          />
          <span v-if="usernameError" class="error-text">{{ usernameError }}</span>
        </div>

        <div class="form-group">
          <input
            v-model="password"
            type="password"
            placeholder="Mot de passe"
            :class="{ 'input-error': passwordError }"
          />
          <span v-if="passwordError" class="error-text">{{ passwordError }}</span>
        </div>

        <button type="submit" class="btn btn-validate">Se connecter</button>
      </form>

      <p class="auth-p">
        Pas encore de compte ?
        <a @click="router.push('/register')">S'inscrire</a>
      </p>
    </div>
  </div>
</template>

<style scoped>
</style>
