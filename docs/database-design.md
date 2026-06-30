# 数据库设计文档

## 一、设计概述

本系统基于 openGauss 数据库设计，共 8 张数据表，涵盖用户账号、学生、教师、课程、班级、选课成绩、权限菜单、操作日志。表设计遵循第三范式，合理设置主键自增、外键关联、非空约束、唯一约束、检查约束与索引，适配 openGauss 数据库特性（BIGSERIAL 自增、CHECK 约束、外键级联等）。

## 二、ER 关系总览

```
sys_user(用户) 1 ──── 1 student(学生)
sys_user(用户) 1 ──── 1 teacher(教师)
class_info(班级) 1 ──── N student(学生)
teacher(教师)   1 ──── N course(课程)
student(学生)   M ──── N course(课程)  [通过 selection 选课成绩表关联]
sys_permission(权限)  独立（按角色控制菜单）
operation_log(日志)   独立（记录操作行为）
```

## 三、数据表详细设计

### 3.1 sys_user（系统用户表）

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| user_id | BIGSERIAL | 主键 | 用户ID |
| username | VARCHAR(50) | 非空，唯一 | 登录用户名 |
| password | VARCHAR(100) | 非空 | 登录密码 |
| role | VARCHAR(20) | 非空，CHECK(ADMIN/TEACHER/STUDENT) | 角色 |
| real_name | VARCHAR(50) | - | 真实姓名 |
| status | VARCHAR(10) | CHECK(ACTIVE/DISABLED) | 账号状态 |
| deleted | SMALLINT | 默认0 | 逻辑删除 |
| create_time | TIMESTAMP | 默认当前 | 创建时间 |
| update_time | TIMESTAMP | 默认当前 | 更新时间 |

### 3.2 class_info（班级表）

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| class_id | BIGSERIAL | 主键 | 班级ID |
| class_name | VARCHAR(50) | 非空，唯一 | 班级名称 |
| grade | VARCHAR(10) | - | 年级 |
| major | VARCHAR(50) | - | 专业 |
| department | VARCHAR(50) | - | 院系 |

### 3.3 student（学生表）

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| student_id | BIGSERIAL | 主键 | 学生ID |
| user_id | BIGINT | 非空，外键→sys_user | 关联用户 |
| student_no | VARCHAR(20) | 非空，唯一 | 学号 |
| name | VARCHAR(50) | 非空 | 姓名 |
| gender | VARCHAR(4) | CHECK(男/女) | 性别 |
| class_id | BIGINT | 外键→class_info | 班级 |
| grade | VARCHAR(10) | - | 年级 |
| major | VARCHAR(50) | - | 专业 |
| phone | VARCHAR(20) | - | 电话 |
| email | VARCHAR(50) | - | 邮箱 |

索引：idx_student_class(class_id)、idx_student_user(user_id)

### 3.4 teacher（教师表）

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| teacher_id | BIGSERIAL | 主键 | 教师ID |
| user_id | BIGINT | 非空，外键→sys_user | 关联用户 |
| teacher_no | VARCHAR(20) | 非空，唯一 | 工号 |
| name | VARCHAR(50) | 非空 | 姓名 |
| gender | VARCHAR(4) | CHECK(男/女) | 性别 |
| department | VARCHAR(50) | - | 院系 |
| title | VARCHAR(20) | - | 职称 |
| phone | VARCHAR(20) | - | 电话 |
| email | VARCHAR(50) | - | 邮箱 |

### 3.5 course（课程表）

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| course_id | BIGSERIAL | 主键 | 课程ID |
| course_no | VARCHAR(20) | 非空，唯一 | 课程编号 |
| course_name | VARCHAR(100) | 非空 | 课程名称 |
| credit | DECIMAL(3,1) | 非空，CHECK(0-10) | 学分 |
| hours | INT | - | 学时 |
| teacher_id | BIGINT | 外键→teacher | 任课教师 |
| capacity | INT | 默认100 | 容量 |
| selected_count | INT | 默认0 | 已选人数 |
| semester | VARCHAR(20) | - | 学期 |
| course_time | VARCHAR(100) | - | 上课时间 |
| location | VARCHAR(50) | - | 上课地点 |
| description | VARCHAR(500) | - | 简介 |
| difficulty | INT | CHECK(1-5) | 难度 |
| status | VARCHAR(10) | CHECK(OPEN/CLOSED) | 状态 |

### 3.6 selection（选课成绩表）

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| selection_id | BIGSERIAL | 主键 | 选课ID |
| student_id | BIGINT | 非空，外键→student | 学生 |
| course_id | BIGINT | 非空，外键→course | 课程 |
| select_time | TIMESTAMP | 默认当前 | 选课时间 |
| score | DECIMAL(5,2) | CHECK(0-100) | 成绩 |
| score_time | TIMESTAMP | - | 录入时间 |
| status | VARCHAR(10) | CHECK(SELECTED/FINISHED/DROPPED) | 状态 |
| semester | VARCHAR(20) | - | 学期 |

### 3.7 sys_permission（权限菜单表）

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| permission_id | BIGSERIAL | 主键 | 权限ID |
| role | VARCHAR(20) | 非空 | 角色 |
| menu_name | VARCHAR(50) | 非空 | 菜单名 |
| path | VARCHAR(100) | - | 路由路径 |
| icon | VARCHAR(50) | - | 图标 |
| sort | INT | 默认0 | 排序 |
| visible | SMALLINT | 默认1 | 是否可见 |

### 3.8 operation_log（操作日志表）

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| log_id | BIGSERIAL | 主键 | 日志ID |
| user_id | BIGINT | - | 用户ID |
| username | VARCHAR(50) | - | 用户名 |
| role | VARCHAR(20) | - | 角色 |
| operation | VARCHAR(200) | - | 操作描述 |
| ip | VARCHAR(50) | - | IP地址 |
| risk_level | VARCHAR(10) | 默认NORMAL | 风险等级 |
| create_time | TIMESTAMP | 默认当前 | 时间 |

## 四、设计特点

1. **主键自增**：使用 openGauss 的 BIGSERIAL 自动生成主键
2. **外键约束**：保证数据完整性，防止孤儿记录
3. **检查约束**：成绩范围、性别、角色、状态等业务规则下沉到数据库
4. **唯一约束**：用户名、学号、工号、课程编号唯一
5. **逻辑删除**：deleted 字段 + Mybatis-Plus @TableLogic 实现
6. **索引优化**：外键字段、查询字段建立索引提升性能
7. **AI 数据支撑**：操作日志表、成绩数据为 AI 分析模块提供数据源
