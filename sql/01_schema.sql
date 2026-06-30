-- ============================================================
-- 学生选课管理系统 SCMS - openGauss 数据库建表脚本
-- 适配 openGauss 5.0+（兼容 PostgreSQL 语法）
-- 使用前请先创建数据库: CREATE DATABASE scms;
-- ============================================================

-- 删除已存在的表（按依赖逆序）
DROP TABLE IF EXISTS operation_log CASCADE;
DROP TABLE IF EXISTS sys_permission CASCADE;
DROP TABLE IF EXISTS selection CASCADE;
DROP TABLE IF EXISTS course CASCADE;
DROP TABLE IF EXISTS teacher CASCADE;
DROP TABLE IF EXISTS student CASCADE;
DROP TABLE IF EXISTS class_info CASCADE;
DROP TABLE IF EXISTS sys_user CASCADE;

-- ============================================================
-- 1. 系统用户表（统一账号密码与角色）
-- ============================================================
CREATE TABLE sys_user (
    user_id     BIGSERIAL       PRIMARY KEY,
    username    VARCHAR(50)     NOT NULL,
    password    VARCHAR(100)    NOT NULL,
    role        VARCHAR(20)     NOT NULL,
    real_name   VARCHAR(50),
    status      VARCHAR(10)     DEFAULT 'ACTIVE',
    deleted     SMALLINT        DEFAULT 0,
    create_time TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_user_username UNIQUE (username),
    CONSTRAINT ck_user_role     CHECK (role IN ('ADMIN', 'TEACHER', 'STUDENT')),
    CONSTRAINT ck_user_status   CHECK (status IN ('ACTIVE', 'DISABLED'))
);
COMMENT ON TABLE  sys_user IS '系统用户表';
COMMENT ON COLUMN sys_user.user_id   IS '用户ID';
COMMENT ON COLUMN sys_user.username  IS '登录用户名';
COMMENT ON COLUMN sys_user.password  IS '登录密码（教学项目明文存储，生产应加密）';
COMMENT ON COLUMN sys_user.role      IS '角色：ADMIN管理员/TEACHER教师/STUDENT学生';
COMMENT ON COLUMN sys_user.real_name IS '真实姓名';
COMMENT ON COLUMN sys_user.status    IS '账号状态：ACTIVE正常/DISABLED禁用';
COMMENT ON COLUMN sys_user.deleted   IS '逻辑删除：0正常 1已删除';

-- ============================================================
-- 2. 班级表
-- ============================================================
CREATE TABLE class_info (
    class_id    BIGSERIAL       PRIMARY KEY,
    class_name  VARCHAR(50)     NOT NULL,
    grade       VARCHAR(10),
    major       VARCHAR(50),
    department  VARCHAR(50),
    deleted     SMALLINT        DEFAULT 0,
    create_time TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_class_name UNIQUE (class_name)
);
COMMENT ON TABLE  class_info IS '班级信息表';
COMMENT ON COLUMN class_info.class_name IS '班级名称';
COMMENT ON COLUMN class_info.grade      IS '年级';
COMMENT ON COLUMN class_info.major      IS '专业';
COMMENT ON COLUMN class_info.department IS '所属院系';

-- ============================================================
-- 3. 学生表
-- ============================================================
CREATE TABLE student (
    student_id  BIGSERIAL       PRIMARY KEY,
    user_id     BIGINT          NOT NULL,
    student_no  VARCHAR(20)     NOT NULL,
    name        VARCHAR(50)     NOT NULL,
    gender      VARCHAR(4),
    class_id    BIGINT,
    grade       VARCHAR(10),
    major       VARCHAR(50),
    phone       VARCHAR(20),
    email       VARCHAR(50),
    deleted     SMALLINT        DEFAULT 0,
    create_time TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_stu_no        UNIQUE (student_no),
    CONSTRAINT fk_stu_user      FOREIGN KEY (user_id)  REFERENCES sys_user(user_id),
    CONSTRAINT fk_stu_class     FOREIGN KEY (class_id) REFERENCES class_info(class_id),
    CONSTRAINT ck_stu_gender    CHECK (gender IN ('男', '女'))
);
COMMENT ON TABLE  student IS '学生信息表';
COMMENT ON COLUMN student.student_no IS '学号';
COMMENT ON COLUMN student.class_id   IS '班级ID';
CREATE INDEX idx_student_class ON student(class_id);
CREATE INDEX idx_student_user  ON student(user_id);

-- ============================================================
-- 4. 教师表
-- ============================================================
CREATE TABLE teacher (
    teacher_id  BIGSERIAL       PRIMARY KEY,
    user_id     BIGINT          NOT NULL,
    teacher_no  VARCHAR(20)     NOT NULL,
    name        VARCHAR(50)     NOT NULL,
    gender      VARCHAR(4),
    department  VARCHAR(50),
    title       VARCHAR(20),
    phone       VARCHAR(20),
    email       VARCHAR(50),
    deleted     SMALLINT        DEFAULT 0,
    create_time TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_tea_no        UNIQUE (teacher_no),
    CONSTRAINT fk_tea_user      FOREIGN KEY (user_id) REFERENCES sys_user(user_id),
    CONSTRAINT ck_tea_gender    CHECK (gender IN ('男', '女'))
);
COMMENT ON TABLE  teacher IS '教师信息表';
COMMENT ON COLUMN teacher.teacher_no IS '工号';
COMMENT ON COLUMN teacher.department IS '所属院系';
COMMENT ON COLUMN teacher.title      IS '职称';
CREATE INDEX idx_teacher_user ON teacher(user_id);

-- ============================================================
-- 5. 课程表
-- ============================================================
CREATE TABLE course (
    course_id      BIGSERIAL    PRIMARY KEY,
    course_no      VARCHAR(20)  NOT NULL,
    course_name    VARCHAR(100) NOT NULL,
    credit         DECIMAL(3,1) NOT NULL,
    hours          INT,
    teacher_id     BIGINT,
    capacity       INT          DEFAULT 100,
    selected_count INT          DEFAULT 0,
    semester       VARCHAR(20),
    course_time    VARCHAR(100),
    location       VARCHAR(50),
    description    VARCHAR(500),
    difficulty     INT          DEFAULT 3,
    status         VARCHAR(10)  DEFAULT 'OPEN',
    deleted        SMALLINT     DEFAULT 0,
    create_time    TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_course_no     UNIQUE (course_no),
    CONSTRAINT fk_course_teacher FOREIGN KEY (teacher_id) REFERENCES teacher(teacher_id),
    CONSTRAINT ck_course_credit CHECK (credit > 0 AND credit <= 10),
    CONSTRAINT ck_course_diff   CHECK (difficulty >= 1 AND difficulty <= 5),
    CONSTRAINT ck_course_status CHECK (status IN ('OPEN', 'CLOSED'))
);
COMMENT ON TABLE  course IS '课程信息表';
COMMENT ON COLUMN course.credit    IS '学分';
COMMENT ON COLUMN course.capacity  IS '课程容量';
COMMENT ON COLUMN course.selected_count IS '已选人数';
COMMENT ON COLUMN course.course_time   IS '上课时间（如：周一3-4节）';
COMMENT ON COLUMN course.difficulty    IS '难度等级1-5';
COMMENT ON COLUMN course.status        IS '开放状态：OPEN/CLOSED';
CREATE INDEX idx_course_teacher  ON course(teacher_id);
CREATE INDEX idx_course_semester ON course(semester);

-- ============================================================
-- 6. 选课成绩表
-- ============================================================
CREATE TABLE selection (
    selection_id BIGSERIAL     PRIMARY KEY,
    student_id   BIGINT        NOT NULL,
    course_id    BIGINT        NOT NULL,
    select_time  TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    score        DECIMAL(5,2),
    score_time   TIMESTAMP,
    status       VARCHAR(10)   DEFAULT 'SELECTED',
    semester     VARCHAR(20),
    deleted      SMALLINT      DEFAULT 0,
    CONSTRAINT fk_sel_student FOREIGN KEY (student_id) REFERENCES student(student_id),
    CONSTRAINT fk_sel_course  FOREIGN KEY (course_id)  REFERENCES course(course_id),
    CONSTRAINT ck_sel_score   CHECK (score IS NULL OR (score >= 0 AND score <= 100)),
    CONSTRAINT ck_sel_status  CHECK (status IN ('SELECTED', 'FINISHED', 'DROPPED'))
);
COMMENT ON TABLE  selection IS '选课成绩表';
COMMENT ON COLUMN selection.score  IS '成绩（NULL表示未录入）';
COMMENT ON COLUMN selection.status IS '状态：SELECTED已选/FINISHED已结课/DROPPED已退选';
CREATE INDEX idx_sel_student ON selection(student_id);
CREATE INDEX idx_sel_course  ON selection(course_id);
CREATE INDEX idx_sel_status  ON selection(status);

-- ============================================================
-- 7. 权限菜单表（控制各角色可见菜单）
-- ============================================================
CREATE TABLE sys_permission (
    permission_id BIGSERIAL    PRIMARY KEY,
    role          VARCHAR(20)  NOT NULL,
    menu_name     VARCHAR(50)  NOT NULL,
    path          VARCHAR(100),
    icon          VARCHAR(50),
    sort          INT          DEFAULT 0,
    visible       SMALLINT     DEFAULT 1
);
COMMENT ON TABLE sys_permission IS '权限菜单表';
CREATE INDEX idx_perm_role ON sys_permission(role);

-- ============================================================
-- 8. 操作日志表（AI 异常行为分析用）
-- ============================================================
CREATE TABLE operation_log (
    log_id      BIGSERIAL     PRIMARY KEY,
    user_id     BIGINT,
    username    VARCHAR(50),
    role        VARCHAR(20),
    operation   VARCHAR(200),
    ip          VARCHAR(50),
    risk_level  VARCHAR(10)   DEFAULT 'NORMAL',
    create_time TIMESTAMP     DEFAULT CURRENT_TIMESTAMP
);
COMMENT ON TABLE  operation_log IS '操作日志表';
COMMENT ON COLUMN operation_log.operation  IS '操作描述';
COMMENT ON COLUMN operation_log.risk_level IS '风险等级：NORMAL/LOW/MEDIUM/HIGH';
CREATE INDEX idx_log_user ON operation_log(user_id);
CREATE INDEX idx_log_time ON operation_log(create_time);

-- ============================================================
-- 建表完成
-- ============================================================
