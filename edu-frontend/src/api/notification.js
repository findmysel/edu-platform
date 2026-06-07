import request from './request'

export const notificationApi = {
  getList: (params) => request.get('/notification/list', { params }),
  markRead: (id) => request.put(`/notification/${id}/read`),
  markAllRead: () => request.put('/notification/read-all'),
  getUnreadCount: () => request.get('/notification/unread-count')
}
