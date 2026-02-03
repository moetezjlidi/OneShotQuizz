<script setup lang="ts">
import { useRouter } from 'vue-router'
import { register } from '../service/authenticationService.ts'
import { useAuthForm } from '../service/useAuthForm.ts'

const router = useRouter()
const {
  username,
  password,
  confirmPassword,
  errorMessage,
  usernameError,
  passwordError,
  confirmPasswordError,
  resetErrors,
  validateForm
} = useAuthForm()

const handleRegister = async () => {
  resetErrors()
  if (!validateForm(true)) return

  try {
    await register({ username: username.value, password: password.value, confirmPassword: confirmPassword.value })
    await router.push('/login')
  } catch (error: any) {
    errorMessage.value =
      error.response?.data?.message ||
      'Erreur lors de l\'inscription. Veuillez réessayer.'
  }
}
</script>


<template>
  <div class="auth-page">
    <div class="auth-container">
      <h1 class="auth-h1">Inscription</h1>

      <div v-if="errorMessage" class="alert alert-error">
        {{ errorMessage }}
      </div>

      <form @submit.prevent="handleRegister">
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

        <div class="form-group">
          <input
            v-model="confirmPassword"
            type="password"
            placeholder="Confirmer le mot de passe"
            :class="{ 'input-error': confirmPasswordError }"
          />
          <span v-if="confirmPasswordError" class="error-text">{{ confirmPasswordError }}</span>
        </div>

        <button type="submit" class="btn btn-validate">S'inscrire</button>
      </form>

      <p class="auth-p">
        Déjà un compte ?
        <a @click="router.push('/login')">Se connecter</a>
      </p>
    </div>
  </div>
</template>

<style scoped>
</style>
