import request from './request'

export function getRecentContactList(userId) {
  return request.get(`/recent-contact/list/${userId}`)
}

export function deleteRecentContact(userId, contactId, contactType) {
  return request.delete('/recent-contact/delete', { params: { userId, contactId, contactType } })
}
