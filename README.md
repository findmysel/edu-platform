# 基于微服务架构的在线教育直播互动平台

## 项目简介

本项目是一套基于 Spring Cloud Alibaba 微服务架构的在线教育直播互动平台，支持实时直播、互动答题、连麦互动、资源共享、数据分析等功能。

---

## 技术栈

### 后端
| 组件 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 3.2.4 | 基础框架 |
| Spring Cloud Alibaba | 2023.0.1.0 | 微服务套件 |
| Nacos | 2.3.x | 服务注册与配置中心 |
| Spring Cloud Gateway | 4.x | API 网关 |
| Sentinel | 1.8.x | 流量控制与熔断 |
| OpenFeign | 4.x | 服务间远程调用 |
| MyBatis-Plus | 3.5.6 | ORM 框架 |
| MySQL | 8.0 | 关系型数据库 |
| Redis | 7.x | 缓存 |
| RocketMQ | 5.x | 消息队列 |
| MinIO | 8.5.9 | 对象存储 |
| SRS | 5.x | 流媒体服务器（RTMP/FLV/WebRTC） |
| JWT | 0.12.5 | 用户认证 |
| WebSocket | - | 实时通信 |

### 前端
| 组件 | 版本 | 说明 |
|------|------|------|
| Vue 3 | 3.4.x | 前端框架 |
| Vite | 5.x | 构建工具 |
| Element Plus | 2.6.x | UI 组件库 |
| Pinia | 2.x | 状态管理 |
| Vue Router | 4.x | 路由管理 |
| flv.js | 1.6.x | FLV 播放器 |
| ECharts | 5.x | 数据可视化 |
| Axios | 1.6.x | HTTP 客户端 |

---

## 项目结构

```
edu-platform/
├── edu-common/          # 公共模块（Result、JWT、异常处理、Redis配置等）
├── edu-gateway/         # API 网关（端口 8080）
├── edu-user/            # 用户服务（端口 8081）
├── edu-live/            # 直播服务（端口 8082）
├── edu-interactive/     # 互动服务（端口 8083，含 WebSocket）
├── edu-resource/        # 资源服务（端口 8084，含 MinIO）
├── edu-analytics/       # 数据分析服务（端口 8085）
├── edu-notification/    # 通知服务（端口 8086，含 WebSocket + RocketMQ）
├── edu-frontend/        # Vue 3 前端（端口 3000）
├── docs/
│   ├── PRD.md           # 产品需求文档
│   ├── sql/init.sql     # 数据库初始化脚本
│   └── srs/srs.conf     # SRS 流媒体配置
├── docker-compose.yml   # 中间件 Docker Compose
└── README.md
```

---

## 快速启动

### 1. 启动中间件（Docker）

```bash
docker-compose up -d
```

启动以下服务：
- MySQL（3306）
- Redis（6379）
- Nacos（8848）
- RocketMQ NameServer（9876）+ Broker（10911）
- MinIO（9000/9001）
- SRS 流媒体服务器（1935/1985/8088）

### 2. 初始化数据库

数据库会在 MySQL 启动时自动执行 `docs/sql/init.sql` 完成初始化。

也可手动执行：
```bash
mysql -uroot -proot123456 < docs/sql/init.sql
```

### 3. 启动后端微服务

按顺序启动（确保 Nacos 已就绪）：

```bash
# 各服务均在 edu-platform 根目录用 Maven 启动
mvn -pl edu-user spring-boot:run
mvn -pl edu-live spring-boot:run
mvn -pl edu-interactive spring-boot:run
mvn -pl edu-resource spring-boot:run
mvn -pl edu-analytics spring-boot:run
mvn -pl edu-notification spring-boot:run
mvn -pl edu-gateway spring-boot:run
```

### 4. 启动前端

```bash
cd edu-frontend
npm install
npm run dev
```

访问 http://localhost:3000

---

## 服务端口一览

| 服务 | 端口 |
|------|------|
| edu-gateway（API 网关） | 8080 |
| edu-user（用户服务） | 8081 |
| edu-live（直播服务） | 8082 |
| edu-interactive（互动服务） | 8083 |
| edu-resource（资源服务） | 8084 |
| edu-analytics（分析服务） | 8085 |
| edu-notification（通知服务） | 8086 |
| edu-frontend（前端） | 3000 |
| Nacos 控制台 | 8848 |
| MinIO 控制台 | 9001 |
| SRS 控制台 | 1985 |

---

## 默认账号

| 账号 | 密码 | 角色 |
|------|------|------|
| admin | admin123456 | 管理员 |

---

## 核心功能

### 用户模块
- 注册/登录（JWT 认证）
- 个人信息管理
- 角色管理（学生/教师/管理员，RBAC）

### 直播模块
- 创建直播间（生成 RTMP 推流地址）
- 直播列表/详情
- 开始/结束直播
- HTTP-FLV 拉流播放

### 互动模块
- WebSocket 实时聊天
- 在线答题（单选/多选/判断）
- 连麦申请/审批
- 分组讨论

### 资源模块
- 文件上传（PDF/PPT/视频/图片）
- 资源列表/搜索
- 文件下载
- 协同过滤个性化推荐

### 数据分析模块
- 学习记录采集
- 学生学习报告
- 教师直播数据
- 平台 DAU 统计

### 通知模块
- 站内通知
- WebSocket 实时推送
- RocketMQ 异步消费

---

## 直播推流说明

使用 OBS 或 FFmpeg 进行推流：

```bash
# FFmpeg 推流示例
ffmpeg -re -i input.mp4 -c copy -f flv rtmp://localhost:1935/live/{stream_key}
```

拉流地址（FLV）：`http://localhost:8088/live/{stream_key}.flv`

---

## API 文档

各服务集成 Knife4j（Swagger UI），启动后访问：
- http://localhost:8081/doc.html（用户服务）
- http://localhost:8082/doc.html（直播服务）
- http://localhost:8084/doc.html（资源服务）
