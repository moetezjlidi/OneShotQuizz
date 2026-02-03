import { ref } from 'vue'

export function useAuthForm() {
  const username = ref('')
  const password = ref('')
  const confirmPassword = ref('')
  const errorMessage = ref('')
  const usernameError = ref('')
  const passwordError = ref('')
  const confirmPasswordError = ref('')

  const resetErrors = () => {
    errorMessage.value = ''
    usernameError.value = ''
    passwordError.value = ''
    confirmPasswordError.value = ''
  }

  const validateUsername = () => {
    const usernameRegex = /^[a-zA-Z0-9]+$/ // lettres et chiffres uniquement
    if (!username.value) {
      usernameError.value = 'Le nom d\'utilisateur est requis'
      return false
    } else if (!usernameRegex.test(username.value)) {
      usernameError.value = 'Le nom d\'utilisateur ne doit contenir que des lettres et des chiffres, sans espaces ni caractères spéciaux'
      return false
    }
    return true
  }

  const validatePassword = (requireConfirm = false) => {
    const passwordRegex = /^(?=.*[A-Z])(?=.*\d).{6,}$/ // 6+ caractères, 1 maj, 1 chiffre
    let valid = true

    if (!password.value) {
      passwordError.value = 'Le mot de passe est requis'
      valid = false
    } else if (!passwordRegex.test(password.value)) {
      passwordError.value = 'Le mot de passe doit contenir au moins 6 caractères, une lettre majuscule et un chiffre'
      valid = false
    }

    if (requireConfirm) {
      if (!confirmPassword.value) {
        confirmPasswordError.value = 'Veuillez confirmer le mot de passe'
        valid = false
      } else if (password.value !== confirmPassword.value) {
        confirmPasswordError.value = 'Les mots de passe ne correspondent pas'
        valid = false
      }
    }

    return valid
  }

  const validateForm = (requireConfirm = false) => {
    resetErrors()
    const isUsernameValid = validateUsername()
    const isPasswordValid = validatePassword(requireConfirm)
    return isUsernameValid && isPasswordValid
  }

  return {
    username,
    password,
    confirmPassword,
    errorMessage,
    usernameError,
    passwordError,
    confirmPasswordError,
    resetErrors,
    validateForm
  }
}
