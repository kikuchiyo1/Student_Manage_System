<p align="center">
  <img src="https://img.shields.io/badge/Java-8+-orange?logo=openjdk" alt="Java">
  <img src="https://img.shields.io/badge/SpringBoot-2.7.18-brightgreen?logo=springboot" alt="SpringBoot">
  <img src="https://img.shields.io/badge/React-18-61DAFB?logo=react" alt="React">
  <img src="https://img.shields.io/badge/openGauss-Database-006eff?logo=postgresql" alt="openGauss">
  <img src="https://img.shields.io/badge/MyBatisPlus-3.5.5-blue" alt="MyBatisPlus">
  <img src="https://img.shields.io/badge/Druid-1.2.20-ff69b4" alt="Druid">
  <img src="https://img.shields.io/badge/License-MIT-yellow" alt="License">
</p>

<h1 align="center">📚 学生选课管理系统</h1>
<h3 align="center"><em>Student Course Management System</em></h3>

<p align="center">
  基于 SpringBoot + Mybatis-Plus + React + openGauss 全栈开发 · 适配高校教学场景 · 集成 10 大 AI 智能模块
</p>

---

## 📑 目录

- [项目简介](#-项目简介)
- [技术架构](#-技术架构)
- [核心功能](#-核心功能)
- [AI 创新亮点](#-ai-创新亮点)
- [快速启动](#-快速启动)
- [项目结构](#-项目结构)
- [数据库设计](#-数据库设计)
- [测试账号](#-测试账号)
- [文档清单](#-文档清单)
- [项目特色](#-项目特色)

---

## 📖 项目简介

本系统是一套完整的高校学生选课管理系统，严格划分 **管理员**、**教师**、**学生** 三大角色，实现账号权限隔离、功能菜单差异化展示，无越权操作。

在传统选课管理基础上，创新性地嵌入 **AI 课程推荐**、**选课风险预警**、**学情智能分析**、**异常数据筛查** 等 10 大轻量化 AI 功能模块——**无需大模型部署**，纯 Java 算法实现，贴合校园选课真实场景。

> 适配高校《openGauss 数据库应用系统开发》课程实验要求，可用于课程设计、实训考核、项目答辩。

---

## 🏗 技术架构

<table>
<tr><th>层级</th><th>技术选型</th><th>版本</th><th>说明</th></tr>
<tr><td>开发工具</td><td>IntelliJ IDEA</td><td>-</td><td>统一开发环境，适配实验教学统一部署</td></tr>
<tr><td>后端框架</td><td>Spring Boot</td><td>2.7.18</td><td>RESTful 风格接口，分层架构</td></tr>
<tr><td>持久层</td><td>MyBatis-Plus</td><td>3.5.5</td><td>简化 CRUD，分页插件，逻辑删除</td></tr>
<tr><td>连接池</td><td>Druid</td><td>1.2.20</td><td>高性能连接池 + SQL 防火墙 + 监控页面</td></tr>
<tr><td>数据库</td><td><b>openGauss</b></td><td>2.x+</td><td>国产数据库，兼容 PostgreSQL 协议</td></tr>
<tr><td>前端框架</td><td>React + Vite</td><td>18 / 5</td><td>组件化开发，热更新</td></tr>
<tr><td>UI 组件</td><td>Ant Design</td><td>5.14</td><td>企业级后台 UI，开箱即用</td></tr>
<tr><td>鉴权</td><td>JWT</td><td>0.9.1</td><td>无状态认证，会话保持，拦截器校验</td></tr>
</table>

### 架构图

```
 ┌─────────────────────────────────────────────────────────────┐
 │                     🌐 前端 React + Vite                    │
 │         管理员 / 教师 / 学生 三角色差异化页面               │
 │         Ant Design 5 + Axios + React Router 6              │
 └──────────────────────┬──────────────────────────────────────┘
                        │  HTTP / JSON  │  /api 代理
 ┌──────────────────────┴──────────────────────────────────────┐
 │                    ⚙ 后端 SpringBoot 2.7                     │
 │  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌─────────────┐ │
 │  │Controller│→│ Service  │→│  Mapper  │→ │   Entity     │ │
 │  │  8 API   │  │  8 Impl  │  │  8 Dao   │  │   8 实体     │ │
 │  └──────────┘  └────┬─────┘  └──────────┘  └─────────────┘ │
 │                     │                                       │
 │  ┌──────────────────┴───────────────────────────────────┐  │
 │  │              🧠 AI 智能模块 (10 个)                    │  │
 │  │  课程推荐 | 风险预警 | 课程测评 | 学情统计             │  │
 │  │  薄弱识别 | 成绩校验 | 异常筛查 | 权限检测 | 智能问答  │  │
 │  └──────────────────────────────────────────────────────┘  │
 └──────────────────────┬──────────────────────────────────────┘
                        │  JDBC (PG Driver) │ 端口 5432
 ┌──────────────────────┴──────────────────────────────────────┐
 │                  🗄 数据库 openGauss                        │
 │            8 张表 · 主键自增 · 外键约束 · 索引优化          │
 └─────────────────────────────────────────────────────────────┘
```

---

## ✨ 核心功能

### 👨‍💼 管理员端

| 功能 | 说明 |
|------|------|
| 仪表盘 | 全局数据总览：学生数、教师数、课程数、选课数 |
| 学生管理 | 增删改查，自动创建登录账号 |
| 教师管理 | 增删改查，关联院系与职称 |
| 课程管理 | 课程信息录入、容量/学分/难度/时间配置 |
| 班级管理 | 班级增删改查 |
| 用户管理 | 账号启用/禁用、密码重置 |
| 🔍 **AI 数据运维** | 全校选课热度、课程满意度分析报告 |
| 🔍 **AI 异常筛查** | 自动检测无效选课、虚假成绩、重复账号 |
| 🔍 **AI 权限校验** | 越权操作检测、异常登录监控 |

### 👨‍🏫 教师端

| 功能 | 说明 |
|------|------|
| 仪表盘 | 个人授课概览 |
| 我的课程 | 授课课程列表 |
| 选课名单 | 查看课程选课学生 |
| 成绩录入 | 单条/批量录入成绩 |
| 成绩查询 | 查询成绩 + 导出报表 |
| 🔍 **AI 学情分析** | 成绩分布图、优秀率/及格率/挂科率、教学建议 |
| 🔍 **AI 薄弱点识别** | 筛查成绩波动大、挂科风险高的学生 |
| 🔍 **AI 成绩校验** | 检测分数异常、批量同分、成绩断层 |

### 🎓 学生端

| 功能 | 说明 |
|------|------|
| 仪表盘 | 个人学业概览：已修学分、平均分 |
| 课程浏览 | 搜索/筛选开放课程、在线选课 |
| 我的选课 | 已选课程列表、退选未结课课程 |
| 我的成绩 | 成绩查询 + 学业成绩单导出 |
| 🔍 **AI 课程推荐** | 基于学业水平智能推荐适配课程 |
| 🔍 **AI 选课预警** | 实时检测时间冲突、学分超标、爆满风险 |
| 🔍 **AI 课程测评** | 课程难度/性价比/推荐指数测评报告 |

### 💬 通用：AI 智能问答助手

右下角悬浮按钮，**7×24 小时**答疑。支持选课规则、学分计算、成绩录入、数据运维等问题，**按角色匹配知识库**。

---

## 🧠 AI 创新亮点

> 全部采用**轻量化 Java 算法**实现，无需大模型部署，无外部 API 依赖

| AI 模块 | 核心算法 | 使用角色 |
|---------|---------|---------|
| **课程推荐** | 多维度加权打分：学业水平 × 难度匹配 + 热度 + 学分合理性 | 学生 |
| **选课预警** | 规则引擎：时间区间相交 + 学分阈值 + 容量比例检测 | 学生 |
| **课程测评** | 综合评分模型：难度指数 + 性价比 + 推荐指数 | 学生 |
| **学情统计** | 描述性统计：均值、标准差、分布分析 | 教师 |
| **薄弱点识别** | 风险评分模型：均分 + 挂科数 + 波动度加权 | 教师 |
| **成绩校验** | 异常检测：2σ 离群分析 + 批量同频检测 | 教师 |
| **异常筛查** | 规则匹配：数据矛盾 + 极值 + 重复检测 | 管理员 |
| **权限校验** | 行为分析：敏感操作 + 多 IP + 批量行为 | 管理员 |
| **数据运维** | 数据聚合：热度排行 + 满意度 + 学分完成度 | 管理员 |
| **智能问答** | 关键词匹配知识库：按角色分类 FAQ，支持 20+ 问题 | 通用 |

---

## 🚀 快速启动

### 前置条件

- ☕ JDK 8+（推荐 JDK 8）
- 🗄 openGauss 2.x+（兼容 PG 协议，端口 5432）
- 📦 Node.js 18+
- 🛠 IntelliJ IDEA（后端）+ VS Code / 终端（前端）

### 第一步：部署数据库

```bash
# 1. 修改 pg_hba.conf：将 sha256 改为 md5
#    位置：$GAUSSHOME/data/pg_hba.conf
#    找到 IPv4 行：host all all 127.0.0.1/32 sha256 → 改为 md5
gsql -d postgres -c "SELECT pg_reload_conf();"

# 2. 执行 SQL 脚本（按顺序）
gsql -d postgres -p 5432 -U postgres -W -f sql/00_setup_db.sql
gsql -d scms    -p 5432 -U scms_user -W -f sql/01_schema.sql
gsql -d scms    -p 5432 -U scms_user -W -f sql/02_init_data.sql
```

### 第二步：启动后端

```bash
cd backend
# IDEA 打开 → 修改 application.yml 中数据库连接信息
# 运行 ScmsApplication.main()
# 后端启动于 http://localhost:8080/api
#
# ⚠ JDK 17+ 需在 IDEA Run Config → VM Options 添加：
#   --add-opens java.base/java.lang.invoke=ALL-UNNAMED
```

### 第三步：启动前端

```bash
cd frontend
npm install
npm run dev
# 前端启动于 http://localhost:5173
# Vite 已配置 /api 代理转发到 localhost:8080
```

### 第四步：访问系统

打开浏览器 → `http://localhost:5173` → 使用下方测试账号登录

---

## 👥 测试账号

> 所有账号默认密码：**123456**

| 角色 | 账号 | 姓名 | 首页 |
|------|------|------|------|
| 👑 管理员 | `admin` | 系统管理员 | `/admin/dashboard` |
| 👨‍🏫 教师 | `teacher1` | 张明（教授） | `/teacher/dashboard` |
| 👨‍🏫 教师 | `teacher2` | 李芳（副教授） | `/teacher/dashboard` |
| 👨‍🏫 教师 | `teacher3` | 王强（讲师） | `/teacher/dashboard` |
| 🎓 学生 | `student1` | 陈思远 | `/student/dashboard` |
| 🎓 学生 | `student2` | 林晓彤 | `/student/dashboard` |
| 🎓 学生 | `student3` | 赵磊（薄弱学生） | `/student/dashboard` |
| 🎓 学生 | `student4` | 周婷 | `/student/dashboard` |
| 🎓 学生 | `student5` | 吴昊 | `/student/dashboard` |
| 🎓 学生 | `student6` | 郑雪 | `/student/dashboard` |

> 💡 **演示建议**：用 `student3` 登录体验 AI 薄弱点识别和选课预警效果；用 `admin` 查看 AI 异常筛查

---

## 📂 项目结构

```
Student_Manage_System/
│
├── backend/                          # SpringBoot 后端项目
│   ├── pom.xml                       # Maven 依赖
│   ├── VM-OPTIONS.txt                # IDEA JVM 启动参数说明
│   └── src/main/
│       ├── java/com/scms/
│       │   ├── ScmsApplication.java  # 启动类
│       │   ├── config/               # Druid/MP/CORS/拦截器配置
│       │   ├── common/               # Result/Constants/异常处理器
│       │   ├── entity/               # 8 个数据库实体
│       │   ├── mapper/               # 8 个数据访问层
│       │   ├── vo/                   # 5 个视图对象（关联查询）
│       │   ├── service/              # 8 个业务接口 + 8 个实现
│       │   ├── controller/           # 13 个 RESTful 控制器
│       │   ├── interceptor/          # JWT 登录拦截器
│       │   ├── ai/                   # 🧠 10 个 AI 模块
│       │   └── util/                 # JWT 工具类
│       └── resources/
│           └── application.yml       # 数据库/JWT/Druid 配置
│
├── frontend/                         # React + Vite 前端项目
│   ├── package.json
│   ├── vite.config.js                # 开发服务器 + API 代理
│   └── src/
│       ├── pages/                    # 27 个页面组件
│       │   ├── admin/                # 管理员 11 页面
│       │   ├── teacher/              # 教师 8 页面
│       │   └── student/              # 学生 7 页面
│       ├── layouts/                  # 主布局（菜单+权限）
│       ├── components/               # QaChat 问答助手悬浮组件
│       ├── router/                   # 路由配置 + 守卫
│       └── utils/                    # axios/token/auth 工具
│
├── sql/                              # 数据库脚本
│   ├── 00_setup_db.sql              # 建库+建用户+授权
│   ├── 01_schema.sql                # 建表（8张表+索引+注释）
│   └── 02_init_data.sql             # 初始数据（用户/课程/成绩）
│
├── docs/                             # 项目文档
│   ├── opengauss-deploy.md          # openGauss 部署教程
│   ├── database-design.md           # 数据库设计文档
│   ├── ai-features.md               # AI 功能模块说明
│   ├── role-guide.md                # 角色功能说明书
│   ├── dev-architecture.md          # 开发架构与实现原理
│   └── ...
│
└── README.md
```

---

## 🗄 数据库设计

| 表名 | 说明 | 核心字段 |
|------|------|---------|
| `sys_user` | 系统用户 | user_id, username, password, role, status |
| `student` | 学生信息 | student_id, user_id, student_no, class_id |
| `teacher` | 教师信息 | teacher_id, user_id, teacher_no, title |
| `course` | 课程信息 | course_id, course_no, credit, teacher_id, capacity |
| `class_info` | 班级信息 | class_id, class_name, grade, major |
| `selection` | 选课成绩 | selection_id, student_id, course_id, score, status |
| `sys_permission` | 权限菜单 | permission_id, role, menu_name, path, icon |
| `operation_log` | 操作日志 | log_id, user_id, operation, risk_level |

> 设计特点：BIGSERIAL 自增 · 外键约束 · CHECK 检查 · 唯一索引 · 逻辑删除 · 完全匹配 openGauss 语法

---

## 📚 文档清单

| 文档 | 说明 |
|------|------|
| [docs/opengauss-deploy.md](docs/opengauss-deploy.md) | openGauss 安装部署完整教程（含 pg_hba 配置、故障排查） |
| [docs/database-design.md](docs/database-design.md) | 数据库 ER 关系、8 张表详细字段设计、索引策略 |
| [docs/ai-features.md](docs/ai-features.md) | 10 大 AI 功能算法原理、接口、使用方式 |
| [docs/role-guide.md](docs/role-guide.md) | 三角色功能清单、权限隔离机制 |
| [docs/dev-architecture.md](docs/dev-architecture.md) | 系统架构、分层设计、技术选型理由、安全设计 |

---

## 🏆 项目特色

### 国产数据库全链路适配
- ✅ 完整的 openGauss 建库 → 建用户 → 建表 → 初始化流程
- ✅ 兼容 openGauss 2.x / 3.x / 5.0 全版本
- ✅ PG 协议无缝对接 JDBC 驱动
- ✅ 低版本语法兼容（无 DBCOMPATIBILITY 依赖）

### AI 创新不依赖大模型
- 10 大 AI 功能模块，纯 Java 算法
- 无需 API Key、无需网络、无需 GPU
- 统计模型 | 规则引擎 | 评分算法 | 知识库匹配

### 三层权限隔离
- 菜单隔离：登录返回角色专属菜单
- 路由守卫：前端校验角色，非本人路由自动重定向
- 数据隔离：教师仅管理自己课程，学生仅查看自己数据
- JWT 拦截：未登录/过期自动拦截

### 文档齐全
- 5 份技术文档 + 本 README
- 数据库 SQL 含完整注释
- IDEA 启动配置说明

---

## 📄 License

MIT License © 2025 - 学生选课管理系统

---

<p align="center">
  <b>⭐ 如果这个项目对你有帮助，请给一个 Star！</b>
</p>
