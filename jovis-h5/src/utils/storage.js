const TOKEN_KEY = 'userId'

export function getUserId() {
  return localStorage.getItem(TOKEN_KEY)
}

export function setUserId(userId) {
  localStorage.setItem(TOKEN_KEY, userId)
}

export function removeUserId() {
  localStorage.removeItem(TOKEN_KEY)
}

export function getNickname() {
  return localStorage.getItem('nickname') || ''
}

export function setNickname(nickname) {
  localStorage.setItem('nickname', nickname)
}
