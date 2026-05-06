# 🛒 电商后台管理系统

> 一站式电商运营管理解决方案，助力企业高效管理商品与订单

## 📋 项目摘要

本项目是一个**商业级电商后台管理系统**，专为电商运营人员设计，提供完整的商品管理和订单管理能力。系统采用现代化的前后端分离架构，当前已整理为单个 Dockerfile 启动模式，具备完善的用户认证、数据校验和错误处理机制。

**核心价值**：
- 🎯 商品全生命周期管理（CRUD、分类、上下架、库存）
- 📦 订单全流程管理（创建、状态流转、库存联动）
- 🔐 安全的 JWT 认证与权限控制
- 🐳 Docker 容器化，零依赖一键启动

---

## 🛠 技术栈

| 层级 | 技术 |
|------|------|
| **Frontend** | Vue 3 + Vite + Element Plus + Pinia + Vue Router |
| **Backend** | Spring Boot 3.2 + MyBatis + Spring Security + JWT |
| **Database** | H2 Embedded |
| **Containerization** | Docker |

---

## 🚀 快速启动

### 前置条件
- Docker 已安装并可正常运行

### 启动步骤

```bash
cd /path/to/608
docker build -f Dockerfile -t ecommerce-608 电商后台系统608
docker run --rm -p 8080:8080 ecommerce-608
```

等待容器启动完成后访问前端页面

---

## 🔗 服务地址

| 服务 | 地址 | 说明 |
|------|------|------|
| Frontend | http://localhost:8080 | Vue 3 单页应用 |
| Backend API | http://localhost:8080/api | Spring Boot REST API |
| H2 Console | http://localhost:8080/h2-console | JDBC URL: `jdbc:h2:mem:ecommerce` |

---

## 🧪 测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | 123456 |
| 普通用户 | user1 | 123456 |

---

## 📱 功能介绍

### 商品管理
- ✅ 商品列表（分页、搜索、筛选）
- ✅ 商品新增 / 编辑 / 删除
- ✅ 商品上下架状态切换
- ✅ 商品分类管理（CRUD）
- ✅ 库存管理（订单创建时自动扣减）

### 订单管理
- ✅ 订单列表（分页、搜索、状态筛选）
- ✅ 订单详情查看
- ✅ 订单状态流转（待支付→待发货→已发货→已完成/已取消）
- ✅ 取消订单自动恢复库存
- ✅ 订单统计仪表盘

### 用户认证
- ✅ 用户注册 / 登录
- ✅ JWT Token 认证
- ✅ 个人中心（资料修改、密码修改）

---

## 📁 项目结构

```
电商后台系统608/
├── README.md                 # 项目文档
├── frontend/                 # 前端项目 (Vue 3)
│   └── src/
├── backend/                  # 后端项目 (Spring Boot)
│   ├── pom.xml
│   └── src/main/
└── backend/src/main/resources/
    ├── schema.sql            # H2建表脚本
    └── data.sql              # 初始化数据
```

---

## ❓ 常见问题

**Q: 数据会保留吗？**  
A: 当前使用的是内存型 H2，服务重启后会重新初始化样例数据。

**Q: 前端访问显示空白或 404？**  
A: 请确认是通过 `http://localhost:8080` 访问，单页路由已经由后端转发到 `index.html`。

**Q: 登录提示密码错误？**  
A: 请使用 `admin / 123456` 登录。
