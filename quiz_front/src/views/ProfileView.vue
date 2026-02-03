<script setup lang="ts">
import { ref } from 'vue'
import { changePassword } from '../service/authenticationService.ts'

const username = ref(localStorage.getItem('username') || '')

const showPasswordForm = ref(false)

const newPassword = ref('')
const confirmNewPassword = ref('')

const message = ref('')
const error = ref('')

const submitChangePassword = async () => {
  error.value = ''
  message.value = ''

  if (!newPassword.value || !confirmNewPassword.value) {
    error.value = 'Tous les champs sont requis'
    return
  }

  if (newPassword.value !== confirmNewPassword.value) {
    error.value = 'Les mots de passe ne correspondent pas'
    return
  }

  const passwordRegex = /^(?=.*[A-Z])(?=.*\d).{6,}$/

  if (!passwordRegex.test(newPassword.value)) {
    error.value = 'Le mot de passe doit contenir au moins 6 caractères, une lettre majuscule et un chiffre'
    return
  }

  try {
    await changePassword({
      username: username.value,
      password: newPassword.value,
      confirmPassword: confirmNewPassword.value
    })

    newPassword.value = ''
    confirmNewPassword.value = ''
    showPasswordForm.value = false
    message.value = 'Mot de passe mis à jour'
  } catch (e) {
    error.value = 'Erreur lors du changement de mot de passe'
  }
}
</script>

<template>
  <div class="profile">
    <header class="profile-header">
      <h1>Profil</h1>
      <p>Connecté en tant que <strong>{{ username }}</strong></p>
    </header>
    <div class="change-password">
      <button class="btn btn-cancel" @click="showPasswordForm = !showPasswordForm"> Modifier le mot de passe</button>
      <div v-if="message" class="alert success">{{ message }}</div>
      <div v-if="error" class="alert error">{{ error }}</div>
      <form v-if="showPasswordForm" class="form" @submit.prevent="submitChangePassword">
        <input
          v-model="newPassword"
          type="password"
          placeholder="Nouveau mot de passe"
        />
        <input
          v-model="confirmNewPassword"
          type="password"
          placeholder="Confirmer le mot de passe"
        />
        <button class="btn btn-validate" type="submit">Valider</button>
      </form>
    </div>
  </div>

</template>

<style scoped>
.profile {
  width: 100%;
  text-align: center;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 2rem;
  background: #faf8f5;
}

.profile-header {
  padding: 2rem;
  background: linear-gradient(135deg, #fdf6ec 0%, #f5d4b8 100%);
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(139, 90, 43, 0.12);
  margin-bottom: 2rem;
  min-width: 400px;
}

.profile-header h1 {
  color: #2b1f12;
  font-size: 2rem;
  font-weight: 700;
  margin-bottom: 0.5rem;
}

.profile-header p {
  color: #6b5d4f;
  font-size: 1.1rem;
  margin: 0;
}

.profile-header strong {
  color: #7a1f1f;
  font-weight: 700;
}

.change-password {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.form {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  background: white;
  padding: 2rem;
  border-radius: 12px;
  width: 350px;
  margin-top: 1rem;
  box-shadow: 0 4px 12px rgba(139, 90, 43, 0.12);
  border: 2px solid #f5e6d3;
}

</style>
