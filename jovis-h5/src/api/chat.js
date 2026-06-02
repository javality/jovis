import request from './request'

export function sendMessage(data) {
  return request.post('/private-chat/send', data)
}

export function getMessages(params) {
  return request.get('/private-chat/messages', { params })
}

export function revokeMessage(operatorId, msgId) {
  return request.post('/private-chat/revoke', null, { params: { operatorId, msgId } })
}
