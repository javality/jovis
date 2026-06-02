import request from './request'

export function createGroup(data) {
  return request.post('/group/create', data)
}

export function getGroupDetail(groupId) {
  return request.get(`/group/${groupId}`)
}

export function getGroupMembers(groupId) {
  return request.get(`/group/${groupId}/members`)
}

export function getUserGroups(userId) {
  return request.get(`/group/user/${userId}/groups`)
}

export function sendGroupMessage(data) {
  return request.post('/group/message/send', data)
}

export function getGroupHistory(groupId, params) {
  return request.get(`/group/${groupId}/messages`, { params })
}

export function revokeGroupMessage(operatorId, msgId) {
  return request.post('/group/message/revoke', null, { params: { operatorId, msgId } })
}

export function addGroupMembers(data) {
  return request.post('/group/members/add', data)
}

export function removeGroupMembers(groupId, userIds) {
  return request.post(`/group/members/remove?groupId=${groupId}`, userIds)
}

export function updateGroup(groupId, params) {
  return request.put(`/group/${groupId}/update`, null, { params })
}

export function dismissGroup(groupId, operatorId) {
  return request.post(`/group/${groupId}/dismiss`, null, { params: { operatorId } })
}

export function muteMembers(groupId, userIds, muteMinutes) {
  return request.post(`/group/${groupId}/mute?muteMinutes=${muteMinutes}`, userIds)
}

export function unmuteMembers(groupId, userIds) {
  return request.post(`/group/${groupId}/unmute`, userIds)
}

export function getMutedMembers(groupId) {
  return request.get(`/group/${groupId}/muted-members`)
}
