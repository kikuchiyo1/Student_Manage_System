# 开发架构与技术说明

## 一、系统架构

本系统采用前后端分离架构：

```
┌──────────────┐     HTTP/JSON      ┌──────────────────┐     JDBC      ┌───────────┐
│  前端 React  │  ←──────────────→  │  后端 SpringBoot │  ←─────────→  │ openGauss │
│  (Vite+Antd) │   /api 代理         │  (Mybatis-Plus)  │  PG协议(5432) │  数据库    │
└──────────────┘                    └──────────────────┘               └───────────┘
```

## 二、后端分层架构

严格遵循 MVC 分层设计：

| 层 | 包 | 职责 |
|----|----|------|
| Controller | com.scms.controller | 接收请求、参数校验、调用 Service、返回 Result |
| Service | com.scms.service | 业务逻辑编排、事务管理 |
| Service Impl | com.scms.service.impl | 业务实现 |
| Mapper(Dao) | com.scms.mapper | 数据库访问，Mybatis-Plus |
| Entity | com.scms.entity | 数据库实体映射 |
| VO | com.scms.vo | 视图对象，多表关联返回 |
| AI | com.scms.ai | AI 创新功能算法模块 |
| Common | com.scms.common | 统一返回、常量、异常处理、上下文 |
| Config | com.scms.config | Mybatis-Plus、跨域、拦截器配置 |
| Interceptor | com.scms.interceptor | JWT 登录拦截 |
| Util | com.scms.util | JWT 工具 |

## 三、技术选型理由

### 3.1 后端
- **SpringBoot 2.7**：成熟稳定，教学适用性广，生态完善
- **Mybatis-Plus 3.5**：简化 CRUD，自带分页/逻辑删除，适配 openGauss（PostgreSQL 方言）
- **Druid**：高性能连接池，监控友好
- **JWT**：无状态鉴权，前后端分离首选

### 3.2 前端
- **React 18 + Vite 5**：现代化构建，热更新快
- **Ant Design 5**：企业级 UI 组件库，适合管理后台
- **React Router 6**：声明式路由，支持路由守卫

### 3.3 数据库
- **openGauss**：国产开源数据库，兼容 PostgreSQL 协议，满足国产化教学需求
- 通过 PostgreSQL JDBC 驱动连接（openGauss 兼容 PG 协议，端口 5432）

## 四、AI 功能实现原理

所有 AI 功能采用**轻量化算法**实现，无需大模型部署：

| AI 模块 | 核心算法 |
|---------|---------|
| 课程推荐 | 多维度加权打分（学业水平×难度匹配 + 热度 + 学分合理性） |
| 选课预警 | 规则引擎（时间区间相交 + 学分阈值 + 容量比例） |
| 课程测评 | 综合评分模型（难度指数 + 性价比 + 推荐指数） |
| 学情统计 | 描述性统计（分布 + 均值 + 标准差） |
| 薄弱点识别 | 风险评分模型（均分 + 挂科数 + 波动度加权） |
| 成绩校验 | 异常检测（2σ 离群 + 同频检测） |
| 异常筛查 | 规则匹配（数据矛盾 + 极值 + 重复） |
| 权限校验 | 行为分析（敏感操作 + 多IP + 批量行为） |
| 智能问答 | 关键词匹配知识库（按角色分类 FAQ） |

## 五、安全设计

1. **JWT 鉴权**：登录签发 token，请求头携带，拦截器校验
2. **会话过期**：token 设 8 小时有效期，过期自动拦截
3. **角色隔离**：三角色菜单/路由/数据三层隔离
4. **逻辑删除**：deleted 字段 + @TableLogic，数据可追溯
5. **参数校验**：成绩范围、必填项、唯一约束多重保障
6. **异常处理**：全局异常处理器统一返回错误信息

## 六、RESTful 接口规范

- 统一前缀 `/api`
- 统一返回 `{code, message, data}`
- 资源化路径：`/students/{id}`、`/courses/page`
- 标准方法：GET 查询、POST 新增、PUT 修改、DELETE 删除

## 七、项目亮点（答辩重点）

1. **全栈自研**：前后端+数据库+AI 全部独立实现，可直接运行
2. **国产数据库适配**：完整 openGauss 部署链路，含建表/初始化/导入导出
3. **9+1 AI 创新**：10 个 AI 功能真实可用，嵌入业务流程，非堆砌
4. **三角色权限体系**：菜单/路由/数据三层隔离，无越权
5. **文档齐全**：部署/设计/AI/角色/架构 5 份文档，满足实验考核
