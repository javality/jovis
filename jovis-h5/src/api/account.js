import request from './request'

export function importAccount(data) {
  return request.post('/account/import', data)
}

export function getAccount(userId) {
  return request.get(`/account/${userId}`)
}

export function getOnlineStatus(userId) {
  return request.get(`/account/${userId}/online-status`)
}

export function searchByNickname(nickname) {
  return request.get('/account/search', { params: { nickname } })
}
