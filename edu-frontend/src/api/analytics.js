import request from './request'

export const analyticsApi = {
  track: (data) => request.post('/analytics/track', data),
  getStudentReport: () => request.get('/analytics/student/report'),
  getTeacherReport: (params) => request.get('/analytics/teacher/report', { params }),
  getAdminOverview: () => request.get('/analytics/admin/overview'),
  getLiveStats: (id) => request.get(`/analytics/live/${id}/stats`)
}
