# smart-admin-server

Spring Boot 后端（课程设计联调版），已提供三角色核心 API、查重算法服务，并完成 MySQL 5.7 持久化。

## 启动前准备

1. 创建数据库：`smart_admin`
2. 修改 `src/main/resources/application.yml` 的 MySQL 账号密码
3. 首次启动会自动执行 `schema.sql` 和 `data.sql`

## 启动

```bash
cd server
mvn spring-boot:run
```

默认端口：`8080`

## 主要接口

- `POST /api/auth/login` 登录（管理员/教师/学生）
- `POST /api/auth/change-password` 修改密码
- `GET /api/admin/overview` 管理后台统计
- `GET /api/admin/users`、`POST /api/admin/users`、`DELETE /api/admin/users/{id}`
- `GET /api/admin/classes`、`POST /api/admin/classes`、`DELETE /api/admin/classes/{id}`
- `GET /api/student/dashboard/{studentId}`
- `POST /api/student/submit` 提交作业（提交即查重）
- `GET /api/teacher/dashboard/{teacherId}`
- `POST /api/teacher/publish/{teacherId}`
- `POST /api/teacher/grade`

## 查重算法

`PlagiarismService` 实现：

1. 文本预处理（分词、去停用词）
2. SimHash 指纹计算 + 海明距离粗筛
3. 余弦相似度精筛，输出重复率

## 数据层说明

- 当前使用 `Spring Data JPA + MySQL`
- 核心表：`sys_user`、`sys_class`、`user_class`、`assignment`、`submission`、`notice`
- 已内置初始化账号：
  - 管理员：`admin / 123456`
  - 教师：`teacher001 / 123456`
  - 学生：`student001 / 123456`
