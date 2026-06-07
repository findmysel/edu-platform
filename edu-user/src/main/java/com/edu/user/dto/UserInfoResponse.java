package com.edu.user.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserInfoResponse {

    private Long id;
    private String username;
    private String nickname;
    private String phone;
    private String email;
    private String avatar;
    private String bio;
    private String role;
    private Integer status;
    private LocalDateTime createTime;
}
