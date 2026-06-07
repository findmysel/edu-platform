package com.edu.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.edu.common.constant.CommonConstants;
import com.edu.common.exception.BusinessException;
import com.edu.common.result.ResultCode;
import com.edu.common.utils.JwtUtils;
import com.edu.user.dto.*;
import com.edu.user.entity.Role;
import com.edu.user.entity.User;
import com.edu.user.entity.UserRole;
import com.edu.user.mapper.RoleMapper;
import com.edu.user.mapper.UserMapper;
import com.edu.user.mapper.UserRoleMapper;
import com.edu.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final UserRoleMapper userRoleMapper;
    private final RoleMapper roleMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public LoginResponse login(LoginRequest request) {
        User user = this.lambdaQuery()
                .eq(User::getUsername, request.getUsername())
                .one();

        if (user == null) {
            throw new BusinessException(ResultCode.LOGIN_FAIL);
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.LOGIN_FAIL);
        }

        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException(ResultCode.ACCOUNT_DISABLED);
        }

        String roleCode = userRoleMapper.findRoleCodeByUserId(user.getId());
        if (roleCode == null) {
            roleCode = CommonConstants.ROLE_STUDENT;
        }

        String accessToken = JwtUtils.generateToken(user.getId(), user.getUsername(), roleCode);
        String refreshToken = JwtUtils.generateRefreshToken(user.getId(), user.getUsername());

        // 缓存Token到Redis
        redisTemplate.opsForValue().set(
                CommonConstants.REDIS_USER_TOKEN + user.getId(),
                accessToken, 2, TimeUnit.HOURS);

        return LoginResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .role(roleCode)
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterRequest request) {
        // 检查用户名是否已存在
        long count = this.lambdaQuery()
                .eq(User::getUsername, request.getUsername())
                .count();
        if (count > 0) {
            throw new BusinessException(ResultCode.USER_ALREADY_EXISTS);
        }

        // 检查手机号是否已注册
        if (StringUtils.hasText(request.getPhone())) {
            long phoneCount = this.lambdaQuery()
                    .eq(User::getPhone, request.getPhone())
                    .count();
            if (phoneCount > 0) {
                throw new BusinessException(ResultCode.PHONE_ALREADY_EXISTS);
            }
        }

        // 创建用户
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname() != null ? request.getNickname() : request.getUsername());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setStatus(1);
        this.save(user);

        // 分配默认角色（学生）
        Role studentRole = roleMapper.selectOne(
                new LambdaQueryWrapper<Role>().eq(Role::getRoleCode, CommonConstants.ROLE_STUDENT));
        if (studentRole != null) {
            UserRole userRole = new UserRole();
            userRole.setUserId(user.getId());
            userRole.setRoleId(studentRole.getId());
            userRoleMapper.insert(userRole);
        }
    }

    @Override
    public UserInfoResponse getUserInfo(Long userId) {
        // 先从缓存获取
        String cacheKey = CommonConstants.REDIS_USER_INFO + userId;
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached instanceof UserInfoResponse) {
            return (UserInfoResponse) cached;
        }

        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        UserInfoResponse response = new UserInfoResponse();
        BeanUtils.copyProperties(user, response);

        String roleCode = userRoleMapper.findRoleCodeByUserId(userId);
        response.setRole(roleCode != null ? roleCode : CommonConstants.ROLE_STUDENT);

        // 缓存30分钟
        redisTemplate.opsForValue().set(cacheKey, response, 30, TimeUnit.MINUTES);

        return response;
    }

    @Override
    public void updateUserInfo(Long userId, UserUpdateRequest request) {
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        if (StringUtils.hasText(request.getNickname())) user.setNickname(request.getNickname());
        if (StringUtils.hasText(request.getPhone())) user.setPhone(request.getPhone());
        if (StringUtils.hasText(request.getEmail())) user.setEmail(request.getEmail());
        if (StringUtils.hasText(request.getAvatar())) user.setAvatar(request.getAvatar());
        if (StringUtils.hasText(request.getBio())) user.setBio(request.getBio());

        this.updateById(user);

        // 清除缓存
        redisTemplate.delete(CommonConstants.REDIS_USER_INFO + userId);
    }

    @Override
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException(ResultCode.OLD_PASSWORD_ERROR);
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        this.updateById(user);
    }

    @Override
    public Page<UserInfoResponse> getUserList(Integer pageNum, Integer pageSize, String keyword) {
        Page<User> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(User::getUsername, keyword)
                    .or().like(User::getNickname, keyword)
                    .or().like(User::getPhone, keyword);
        }
        wrapper.orderByDesc(User::getCreateTime);

        Page<User> userPage = this.page(page, wrapper);

        Page<UserInfoResponse> responsePage = new Page<>(userPage.getCurrent(), userPage.getSize(), userPage.getTotal());
        responsePage.setRecords(userPage.getRecords().stream().map(user -> {
            UserInfoResponse response = new UserInfoResponse();
            BeanUtils.copyProperties(user, response);
            String roleCode = userRoleMapper.findRoleCodeByUserId(user.getId());
            response.setRole(roleCode != null ? roleCode : CommonConstants.ROLE_STUDENT);
            return response;
        }).toList());

        return responsePage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRole(Long userId, String roleCode) {
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        Role role = roleMapper.selectOne(
                new LambdaQueryWrapper<Role>().eq(Role::getRoleCode, roleCode));
        if (role == null) {
            throw new BusinessException("角色不存在");
        }

        // 删除旧角色关联
        userRoleMapper.delete(
                new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId));

        // 创建新角色关联
        UserRole userRole = new UserRole();
        userRole.setUserId(userId);
        userRole.setRoleId(role.getId());
        userRoleMapper.insert(userRole);

        // 清除缓存
        redisTemplate.delete(CommonConstants.REDIS_USER_INFO + userId);
    }

    @Override
    public void updateUserStatus(Long userId, Integer status) {
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        user.setStatus(status);
        this.updateById(user);

        redisTemplate.delete(CommonConstants.REDIS_USER_INFO + userId);
    }
}
