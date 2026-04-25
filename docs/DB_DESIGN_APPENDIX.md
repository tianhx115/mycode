# 数据库设计附录（可直接放论文附录）

## A.1 表结构说明

### 1) `sys_user`（系统用户表）

| 字段名 | 类型 | 约束 | 说明 |
|---|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| username | VARCHAR(64) | UNIQUE, NOT NULL | 登录账号 |
| password | VARCHAR(128) | NOT NULL | 密码哈希 |
| real_name | VARCHAR(64) | NOT NULL | 真实姓名 |
| role | VARCHAR(16) | NOT NULL | 角色（ADMIN/TEACHER/STUDENT） |

### 2) `sys_class`（班级表）

| 字段名 | 类型 | 约束 | 说明 |
|---|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| name | VARCHAR(64) | NOT NULL | 班级名称 |
| teacher_id | BIGINT | NOT NULL | 任课教师ID |

### 3) `user_class`（用户-班级关系表）

| 字段名 | 类型 | 约束 | 说明 |
|---|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| user_id | BIGINT | NOT NULL | 用户ID |
| class_id | BIGINT | NOT NULL | 班级ID |

### 4) `assignment`（作业表）

| 字段名 | 类型 | 约束 | 说明 |
|---|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| title | VARCHAR(128) | NOT NULL | 作业标题 |
| content | TEXT | NOT NULL | 作业内容 |
| type | VARCHAR(16) | NOT NULL | 作业类型（text/file） |
| class_id | BIGINT | NOT NULL | 班级ID |
| teacher_id | BIGINT | NOT NULL | 发布教师ID |
| deadline | VARCHAR(32) | NOT NULL | 截止时间 |
| attachment_url | VARCHAR(255) |  | 附件地址 |
| created_at | VARCHAR(32) | NOT NULL | 发布时间 |

### 5) `submission`（作业提交表）

| 字段名 | 类型 | 约束 | 说明 |
|---|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| assignment_id | BIGINT | NOT NULL | 作业ID |
| student_id | BIGINT | NOT NULL | 学生ID |
| content | TEXT |  | 提交文本 |
| file_url | VARCHAR(255) |  | 文件地址 |
| submitted_at | VARCHAR(32) | NOT NULL | 提交时间 |
| score | DOUBLE |  | 分数 |
| feedback | TEXT |  | 评语 |
| plagiarism_rate | DOUBLE |  | 查重率 |
| report_json | TEXT |  | 查重详情JSON |

### 6) `notice`（通知表）

| 字段名 | 类型 | 约束 | 说明 |
|---|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| student_id | BIGINT | NOT NULL | 学生ID |
| title | VARCHAR(64) | NOT NULL | 通知标题 |
| message | TEXT | NOT NULL | 通知内容 |
| created_at | VARCHAR(32) | NOT NULL | 创建时间 |

## A.2 索引设计

- `user_class(user_id)`、`user_class(class_id)`
- `assignment(class_id)`、`assignment(teacher_id)`
- `submission(assignment_id)`、`submission(student_id)`
- `notice(student_id)`

## A.3 设计说明

- 通过 `user_class` 实现用户与班级多对多关联，满足教师带多个班、学生属于班级的业务关系
- 查重结果单独保存在 `submission`，便于批改与学情联动查询
- 角色字段统一枚举值，便于后续做权限控制扩展
