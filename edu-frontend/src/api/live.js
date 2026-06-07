import request from './request'

export const liveApi = {
  createRoom: (data) => request.post('/live/room/create', data),
  getRoomList: (params) => request.get('/live/room/list', { params }),
  getRoomDetail: (id) => request.get(`/live/room/${id}`),
  updateRoom: (id, data) => request.put(`/live/room/${id}`, data),
  startLive: (id) => request.post(`/live/room/${id}/start`),
  stopLive: (id) => request.post(`/live/room/${id}/stop`),
  getPushUrl: (id) => request.get(`/live/room/${id}/push-url`),
  getPullUrl: (id) => request.get(`/live/room/${id}/pull-url`),
  deleteRoom: (id) => request.delete(`/live/room/${id}`)
}
