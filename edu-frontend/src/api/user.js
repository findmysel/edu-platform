import request from './request'

export const userApi = {
  login: (data) => request.post('/user/login', data),
  register: (data) => request.post('/user/register', data),
  getUserInfo: () => request.get('/user/info'),
  updateUserInfo: (data) => request.put('/user/update', data),
  changePassword: (params) => request.put('/user/password', null, { params }),
  getUserList: (params) => request.get('/user/list', { params }),
  assignRole: (params) => request.put('/user/role', null, { params }),
  updateStatus: (params) => request.put('/user/status', null, { params })
}
