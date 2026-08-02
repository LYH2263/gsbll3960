# LovEat - 个性化饮食决策与烹饪辅助平台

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
- 用户管理：手机号/邮箱注册登录、JWT 鉴权、昵称头像口味偏好维护
- 菜品库：菜品 CRUD、分类/标签管理、高级筛选随机推荐、行为埋点记录
- 食材库：系统预置食材、菜品食材用量关联、采购建议展示
- 采购经验：按食材记录采购单价/地点/技巧，支持历史经验回看
- 采购清单：多菜品一键合并食材清单、总需求量计算、采购完成勾选
- 烹饪教程：菜品分步图文教程、烹饪模式上一步/下一步导航

## 🐳 容器说明
- 所有服务均在 `docker-compose.yml` 中定义（frontend/backend/db）。
- 前端通过 Nginx 反向代理 `/api` 到后端容器 `backend`。
- 后端通过服务名 `db` 连接 MySQL，并在启动时自动初始化表结构与种子数据。
