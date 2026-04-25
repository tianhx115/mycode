# 智能作业查重与管理系统

本项目已包含三端：

- Web 管理端（Vue3 + Element Plus）
- Spring Boot 后端（MySQL + JWT + BCrypt）
- Android 移动端（Kotlin + Retrofit + MPAndroidChart）

覆盖以下核心能力：

- 移动端角色（学生、教师）统一登录与修改密码
- 学生端：个人信息、通知、作业查看下载、作业提交
- 教师端：班级作业发布、查重结果查看、作业评分、学情报告
- 后台端（管理员）：师生用户管理、班级管理、统计总览
- 智能查重：`SimHash` 粗筛 + `余弦相似度` 精筛

## Web 运行方式

```bash
npm install
npm run dev
```

## 后端运行方式

```bash
cd server
mvn spring-boot:run
```

数据库请先创建：`smart_admin`。

## Android 运行方式

使用 Android Studio 打开 `android-app` 即可运行。  
详细说明见：`android-app/README.md`

## 默认测试账号

- 管理员：`admin / 123456`
- 教师：`teacher001 / 123456`
- 学生：`student001 / 123456`

## 交付文档

- Android 发布检查：`android-app/RELEASE_CHECKLIST.md`
- Android 答辩脚本：`android-app/DEMO_SCRIPT.md`
- 论文草稿章节：`docs/THESIS_CHAPTER_DRAFT.md`
- 测试报告模板：`docs/TEST_REPORT_TEMPLATE.md`
- 数据库设计附录：`docs/DB_DESIGN_APPENDIX.md`
