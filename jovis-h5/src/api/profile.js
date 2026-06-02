import request from './request'

export function setProfile(data) {
  return request.post('/profile/set', data)
}

export function getProfile(userId) {
  return request.get(`/profile/${userId}`)
}
