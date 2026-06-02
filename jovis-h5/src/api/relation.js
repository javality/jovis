import request from './request'

export function addFriend(data) {
  return request.post('/relation/friend/add', data)
}

export function deleteFriend(userId, friendId) {
  return request.delete('/relation/friend/delete', { params: { userId, friendId } })
}

export function getFriendList(userId) {
  return request.get(`/relation/friend/list/${userId}`)
}
