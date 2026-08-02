# LovEat - 家庭备餐采购与厨务执行协同平台

## 🛠 技术栈
- Frontend: Vue 3 + Vite + Element-Plus + Zod
- Backend: Java 17 + Spring Boot + MyBatis-Plus + JWT
- Database: MySQL 8.0

## 🚀 启动指南 (How to Run)
1. 确保 Docker Desktop 已启动。
2. 在 `label-3960` 根目录执行：`docker compose up --build`
3. 等待容器启动完成后访问前端页面。

## 🔗 服务地址 (Services)
- Frontend: http://localhost:3960
- Backend Swagger: http://localhost:8960/swagger-ui/index.html
- Backend Health: http://localhost:8960/api/health
- Database: localhost:13960 (user: app / pass: app)

## 🧪 测试账号
- Admin: admin@loveat.com / 123456
- User: demo@loveat.com / 123456

## ✨ 功能清单
- 用户管理：手机号/邮箱注册登录、JWT 鉴权、昵称头像与口味偏好维护
- 备餐方案库：方案 CRUD、分类/标签管理、高级筛选与随机推荐、行为埋点记录
- 原料主数据：系统预置原料、方案用量关联、采购建议展示
- 采购经验：按原料记录单价/地点/技巧，支持历史经验回看
- 采购清单：多方案一键合并原料清单、总需求量计算、采购完成勾选
- 厨务执行：方案分步图文指引、执行模式上一步/下一步导航

## 🐳 容器说明
- 所有服务均在 `docker-compose.yml` 中定义（frontend/backend/db）。
- 前端通过 Nginx 反向代理 `/api` 到后端容器 `backend`。
- 后端通过服务名 `db` 连接 MySQL，并在启动时自动初始化表结构与种子数据。
