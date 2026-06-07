# 基于微服务架构的在线教育直播互动平台 — 产品需求文档 (PRD)

## 1. 项目概述

### 1.1 项目名称
基于微服务架构的在线教育直播互动平台

### 1.2 项目背景
随着在线教育的快速发展，传统单体架构已难以满足大规模直播互动教学场景下的高并发、低延迟和弹性扩展需求。本项目基于微服务架构，构建一个支持实时直播授课、多种教学互动、资源管理与个性化推荐的在线教育平台。

### 1.3 项目目标
- 构建"前端层 - API网关层 - 服务层 - 数据层"四层微服务架构
- 拆分6个核心微服务，各服务独立部署、独立运行
- 支持≥1000人同时在线观看直播，≥500人实时互动
- 直播延迟≤500ms，互动响应时间≤1s
- 个性化推荐准确率≥70%

### 1.4 技术架构总览

```
┌─────────────────────────────────────────────────┐
│                   前端层                         │
│          Vue 3 + Element Plus + WebRTC           │
├─────────────────────────────────────────────────┤
│                 API 网关层                        │
│       Spring Cloud Gateway + Sentinel            │
├─────────────────────────────────────────────────┤
│                   服务层                         │
│  ┌──────────┐ ┌──────────┐ ┌──────────────────┐ │
│  │ 用户服务  │ │ 直播服务  │ │   互动服务       │ │
│  └──────────┘ └──────────┘ └──────────────────┘ │
│  ┌──────────┐ ┌──────────┐ ┌──────────────────┐ │
│  │ 资源服务  │ │数据分析服务│ │   通知服务       │ │
│  └──────────┘ └──────────┘ └──────────────────┘ │
│         Nacos (注册/配置) + OpenFeign + MQ        │
├─────────────────────────────────────────────────┤
│                   数据层                         │
│     MySQL 8.0 + Redis + MinIO + RocketMQ         │
└─────────────────────────────────────────────────┘
```

---

## 2. 用户角色

| 角色 | 描述 | 核心权限 |
|------|------|---------|
| **学生** | 平台学习者 | 观看直播、参与互动、浏览/下载资源、查看学习报告 |
| **教师** | 课程讲师 | 创建/管理直播间、发起互动活动、上传资源、查看教学数据 |
| **管理员** | 平台管理者 | 用户管理、课程审核、系统配置、数据统计总览 |

---

## 3. 功能模块详细设计

### 3.1 用户服务 (edu-user)

#### 3.1.1 用户注册与登录
- **注册方式**: 用户名+密码、手机号+验证码
- **密码加密**: BCrypt算法
- **登录认证**: JWT Token机制，Token有效期2小时，支持刷新Token
- **第三方登录**: 预留接口（微信登录）

#### 3.1.2 用户信息管理
- 个人资料编辑（头像、昵称、简介）
- 头像上传（对接MinIO）
- 密码修改、手机号绑定

#### 3.1.3 角色与权限管理
- RBAC权限模型（用户-角色-权限）
- 三种角色：学生、教师、管理员
- 基于注解的接口级权限控制

#### 3.1.4 接口列表
| 接口 | 方法 | 描述 |
|------|------|------|
| `/api/user/register` | POST | 用户注册 |
| `/api/user/login` | POST | 用户登录 |
| `/api/user/info` | GET | 获取用户信息 |
| `/api/user/update` | PUT | 更新用户信息 |
| `/api/user/password` | PUT | 修改密码 |
| `/api/user/list` | GET | 用户列表（管理员） |
| `/api/user/role` | PUT | 分配角色（管理员） |

---

### 3.2 直播服务 (edu-live)

#### 3.2.1 直播间管理
- 创建直播间（标题、封面、简介、预定时间）
- 直播间列表（分页、分类、搜索）
- 直播间状态管理（未开始、直播中、已结束）
- 直播间详情页

#### 3.2.2 直播推拉流
- **推流协议**: RTMP（教师端通过OBS等工具推流到SRS服务器）
- **拉流协议**: HTTP-FLV / WebRTC（学生端低延迟观看）
- **SRS流媒体服务器**: 负责转码、分发
- **推流地址生成**: 服务端生成带鉴权Token的推流地址
- **多终端支持**: PC浏览器、移动端浏览器

#### 3.2.3 直播回放
- 直播录制（SRS自动录制为FLV/MP4）
- 回放切片（按时间段切片，方便回看）
- 回放列表与播放

#### 3.2.4 接口列表
| 接口 | 方法 | 描述 |
|------|------|------|
| `/api/live/room/create` | POST | 创建直播间 |
| `/api/live/room/list` | GET | 直播间列表 |
| `/api/live/room/{id}` | GET | 直播间详情 |
| `/api/live/room/{id}` | PUT | 更新直播间 |
| `/api/live/room/{id}/start` | POST | 开始直播 |
| `/api/live/room/{id}/stop` | POST | 结束直播 |
| `/api/live/room/{id}/push-url` | GET | 获取推流地址 |
| `/api/live/room/{id}/pull-url` | GET | 获取拉流地址 |
| `/api/live/replay/list` | GET | 回放列表 |
| `/api/live/replay/{id}` | GET | 回放详情 |

---

### 3.3 互动服务 (edu-interactive)

#### 3.3.1 实时聊天
- WebSocket长连接
- 直播间公屏聊天
- 消息类型：文字、表情、图片
- 聊天记录存储与查询
- 敏感词过滤

#### 3.3.2 实时答题
- 教师发起答题（单选/多选/判断）
- 学生实时作答
- 答题结果统计与展示
- 答题排行榜

#### 3.3.3 连麦互动
- 学生申请连麦
- 教师同意/拒绝连麦
- 支持最多16人同时连麦
- WebRTC信令交换（通过WebSocket）

#### 3.3.4 分组讨论
- 教师创建讨论组
- 随机/手动分组
- 组内独立聊天频道
- 讨论结果汇报

#### 3.3.5 接口列表
| 接口 | 方法 | 描述 |
|------|------|------|
| `ws://host/ws/chat/{roomId}` | WebSocket | 实时聊天 |
| `/api/interactive/quiz/create` | POST | 创建答题 |
| `/api/interactive/quiz/{id}/answer` | POST | 提交答案 |
| `/api/interactive/quiz/{id}/result` | GET | 答题结果 |
| `/api/interactive/mic/apply` | POST | 申请连麦 |
| `/api/interactive/mic/approve` | POST | 同意连麦 |
| `/api/interactive/mic/reject` | POST | 拒绝连麦 |
| `/api/interactive/group/create` | POST | 创建讨论组 |
| `/api/interactive/group/{id}/join` | POST | 加入讨论组 |

---

### 3.4 资源服务 (edu-resource)

#### 3.4.1 资源上传与管理
- 支持格式：视频(MP4)、文档(PDF/PPT/DOC)、图片(JPG/PNG)
- MinIO对象存储
- 断点续传（分片上传）
- 资源分类与标签
- 资源审核（管理员）

#### 3.4.2 资源浏览与下载
- 资源列表（分页、搜索、分类筛选）
- 在线预览（PDF/图片）
- 资源下载（带权限校验）
- 下载次数统计

#### 3.4.3 个性化推荐
- **算法**: 基于用户的协同过滤推荐
- **数据源**: 用户浏览记录、下载记录、观看时长
- **推荐内容**: 课程资源、直播间
- **目标**: 推荐准确率≥70%

#### 3.4.4 接口列表
| 接口 | 方法 | 描述 |
|------|------|------|
| `/api/resource/upload/init` | POST | 初始化分片上传 |
| `/api/resource/upload/part` | POST | 上传分片 |
| `/api/resource/upload/complete` | POST | 完成上传 |
| `/api/resource/list` | GET | 资源列表 |
| `/api/resource/{id}` | GET | 资源详情 |
| `/api/resource/{id}/download` | GET | 下载资源 |
| `/api/resource/recommend` | GET | 个性化推荐 |
| `/api/resource/category/list` | GET | 分类列表 |

---

### 3.5 数据分析服务 (edu-analytics)

#### 3.5.1 学习行为采集
- 直播观看时长记录
- 互动参与次数统计
- 资源浏览/下载记录
- 答题正确率统计

#### 3.5.2 数据报表
- 学生个人学习报告
- 教师教学数据概览（观看人数、互动率、答题正确率）
- 管理员平台数据总览（DAU、直播场次、资源使用量）
- 数据可视化图表

#### 3.5.3 接口列表
| 接口 | 方法 | 描述 |
|------|------|------|
| `/api/analytics/track` | POST | 上报行为数据 |
| `/api/analytics/student/report` | GET | 学生学习报告 |
| `/api/analytics/teacher/report` | GET | 教师教学报告 |
| `/api/analytics/admin/overview` | GET | 平台数据总览 |
| `/api/analytics/live/{id}/stats` | GET | 直播间统计 |

---

### 3.6 通知服务 (edu-notification)

#### 3.6.1 站内通知
- 系统公告
- 直播开始提醒
- 互动结果通知
- 消息已读/未读状态

#### 3.6.2 实时推送
- WebSocket推送（在线用户）
- RocketMQ异步消息处理

#### 3.6.3 接口列表
| 接口 | 方法 | 描述 |
|------|------|------|
| `/api/notification/list` | GET | 通知列表 |
| `/api/notification/{id}/read` | PUT | 标记已读 |
| `/api/notification/read-all` | PUT | 全部已读 |
| `/api/notification/unread-count` | GET | 未读数量 |
| `ws://host/ws/notification` | WebSocket | 实时推送 |

---

## 4. 非功能需求

### 4.1 性能要求
| 指标 | 目标值 |
|------|--------|
| 直播延迟 | ≤500ms |
| 互动响应时间 | ≤1s |
| 同时在线人数 | ≥1000人 |
| 实时互动人数 | ≥500人 |
| 推荐准确率 | ≥70% |
| 系统连续运行 | 72小时无故障 |
| 直播中断率 | ≤0.5% |
| CPU使用率 | ≤70% |
| 内存占用 | ≤8GB |

### 4.2 安全要求
- 密码加密：BCrypt
- 传输加密：AES + HTTPS
- JWT Token鉴权
- 接口级权限控制
- SQL注入防护（MyBatis参数化查询）
- XSS防护
- 数据定期备份

### 4.3 兼容性要求
- 主流浏览器：Chrome、Firefox、Safari、Edge
- 移动设备：Android 9.0+、iOS 13.0+
- 响应式布局适配

---

## 5. 数据库设计概要

### 5.1 用户服务数据库 (edu_user)
- `user` — 用户基本信息表
- `role` — 角色表
- `user_role` — 用户角色关联表
- `permission` — 权限表
- `role_permission` — 角色权限关联表

### 5.2 直播服务数据库 (edu_live)
- `live_room` — 直播间表
- `live_record` — 直播记录表
- `live_replay` — 回放表

### 5.3 互动服务数据库 (edu_interactive)
- `chat_message` — 聊天消息表
- `quiz` — 答题表
- `quiz_question` — 题目表
- `quiz_answer` — 答题记录表
- `mic_request` — 连麦请求表
- `discussion_group` — 讨论组表

### 5.4 资源服务数据库 (edu_resource)
- `resource` — 资源信息表
- `resource_category` — 资源分类表
- `upload_record` — 上传记录表
- `download_record` — 下载记录表
- `user_behavior` — 用户行为记录表（推荐用）

### 5.5 数据分析服务数据库 (edu_analytics)
- `learning_record` — 学习记录表
- `watch_record` — 观看记录表
- `analytics_report` — 分析报告表

### 5.6 通知服务数据库 (edu_notification)
- `notification` — 通知表
- `notification_read` — 已读记录表

---

## 6. 技术栈明细

| 分类 | 技术 | 版本 |
|------|------|------|
| 后端框架 | Spring Boot | 3.2.x |
| 微服务 | Spring Cloud Alibaba | 2022.0.x |
| 服务注册/配置 | Nacos | 2.3.x |
| 服务网关 | Spring Cloud Gateway | 4.1.x |
| 流控熔断 | Sentinel | 1.8.x |
| 服务调用 | OpenFeign | 4.1.x |
| ORM | MyBatis-Plus | 3.5.x |
| 数据库 | MySQL | 8.0 |
| 缓存 | Redis | 7.x |
| 消息队列 | RocketMQ | 5.x |
| 对象存储 | MinIO | latest |
| 流媒体 | SRS | 5.x |
| 前端框架 | Vue | 3.4.x |
| UI组件库 | Element Plus | 2.x |
| 构建工具 | Vite | 5.x |
| 状态管理 | Pinia | 2.x |
| 容器化 | Docker + Docker Compose | latest |
