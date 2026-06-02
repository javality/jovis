import axios from 'axios'

export function uploadImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  return axios.post('/api/file/upload/image', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function uploadAudio(file) {
  const formData = new FormData()
  formData.append('file', file)
  return axios.post('/api/file/upload/audio', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
