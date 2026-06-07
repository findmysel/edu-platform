import request from './request'
import axios from 'axios'

export const resourceApi = {
  getList: (params) => request.get('/resource/list', { params }),
  getDetail: (id) => request.get(`/resource/${id}`),
  getDownloadUrl: (id) => request.get(`/resource/${id}/download`),
  deleteResource: (id) => request.delete(`/resource/${id}`),
  approve: (id, status) => request.put(`/resource/${id}/approve`, null, { params: { status } }),
  getRecommendations: (params) => request.get('/resource/recommend', { params }),
  recordBehavior: (params) => request.post('/resource/behavior', null, { params }),
  upload: (formData, onProgress) => {
    const token = localStorage.getItem('token')
    return axios.post('/api/resource/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
        'Authorization': token ? `Bearer ${token}` : ''
      },
      onUploadProgress: onProgress
    }).then(res => {
      if (res.data.code === 200) return res.data.data
      return Promise.reject(new Error(res.data.message))
    })
  }
}
