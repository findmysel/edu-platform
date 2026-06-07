package com.edu.user.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.edu.user.dto.*;
import com.edu.user.entity.User;

public interface UserService extends IService<User> {

    LoginResponse login(LoginRequest request);

    void register(RegisterRequest request);

    UserInfoResponse getUserInfo(Long userId);

    void updateUserInfo(Long userId, UserUpdateRequest request);

    void changePassword(Long userId, String oldPassword, String newPassword);

    Page<UserInfoResponse> getUserList(Integer pageNum, Integer pageSize, String keyword);

    void assignRole(Long userId, String roleCode);

    void updateUserStatus(Long userId, Integer status);
}
