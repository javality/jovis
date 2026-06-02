import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore('user', () => {
  const userId = ref(localStorage.getItem('userId') || '')
  const nickname = ref(localStorage.getItem('nickname') || '')
  const avatar = ref(localStorage.getItem('avatar') || '')
  const profile = ref(null)

  function setUser(id, name, avatarUrl = '') {
    userId.value = id
    nickname.value = name
    if (avatarUrl) {
      avatar.value = avatarUrl
      localStorage.setItem('avatar', avatarUrl)
    }
    localStorage.setItem('userId', id)
    localStorage.setItem('nickname', name)
  }

  function setAvatar(url) {
    avatar.value = url
    localStorage.setItem('avatar', url)
  }

  function clearUser() {
    userId.value = ''
    nickname.value = ''
    avatar.value = ''
    profile.value = null
    localStorage.removeItem('userId')
    localStorage.removeItem('nickname')
    localStorage.removeItem('avatar')
  }

  return { userId, nickname, avatar, profile, setUser, setAvatar, clearUser }
})
