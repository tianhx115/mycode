# Android 发布检查清单

## 1. 环境与版本

- [ ] Android Studio 可正常 Sync `android-app`
- [ ] `minSdk`、`targetSdk` 符合要求（当前 `24 / 34`）
- [ ] 后端地址配置正确（模拟器 `10.0.2.2`，真机改局域网 IP）

## 2. 功能回归

- [ ] 登录（管理员/教师/学生）成功
- [ ] 自动登录跳转正确（Splash）
- [ ] Token 失效后自动返回登录页
- [ ] 学生端：查看作业、提交通道、通知、改密
- [ ] 教师端：发布、批改、查重、学情图表、改密
- [ ] 管理员端：总览、用户列表、班级列表、改密
- [ ] 列表点击可进入详情页

## 3. 数据联调

- [ ] Spring Boot 后端已运行在 `8080`
- [ ] MySQL 数据库 `smart_admin` 可访问
- [ ] 初始化数据存在（admin / teacher001 / student001）

## 4. 打包配置

- [ ] `versionCode` +1
- [ ] `versionName` 更新（如 `1.1.0`）
- [ ] Release 签名文件已配置（`keystore`）
- [ ] `minifyEnabled` 按需要开启

## 5. 交付材料

- [ ] APK 文件
- [ ] 后端启动说明
- [ ] 数据库初始化 SQL
- [ ] 答辩演示脚本（见 `DEMO_SCRIPT.md`）
