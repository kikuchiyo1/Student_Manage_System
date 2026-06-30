-- ============================================================
-- openGauss 数据库部署脚本 — 兼容 openGauss 2.x/3.x/5.0
-- 用途：创建 scms 数据库 + scms_user 应用账号 + 授权
-- 执行：gsql -d postgres -p 5432 -U postgres -W -f sql/00_setup_db.sql
-- ⚠ 本地轻量化 openGauss（社区版）超级管理员 = postgres，企业版 = omm
--   根据你的环境将 -U 后面替换为实际超级管理员用户名
-- ============================================================

-- ============================================================
-- 第1步：清理已存在的角色（反序处理权限依赖）
-- ============================================================

-- 1.1 先回收 public schema 权限（否则 DROP USER 会因依赖报错）
REVOKE ALL ON SCHEMA public FROM scms_user;
-- 1.2 转移 scms_user 拥有对象的归属（如已存在）
REASSIGN OWNED BY scms_user TO postgres;
-- 1.3 删除 scms_user 拥有的所有对象（清理级联依赖）
DROP OWNED BY scms_user CASCADE;
-- 1.4 删除角色本身（此时无权限依赖）
DROP USER IF EXISTS scms_user;

-- 1.5 删除已存在的 scms 数据库（回收连接）
--     如果当前有连接，先断开
SELECT pg_terminate_backend(pg_stat_activity.pid)
  FROM pg_stat_activity
 WHERE pg_stat_activity.datname = 'scms'
   AND pid <> pg_backend_pid();
DROP DATABASE IF EXISTS scms;

-- ============================================================
-- 第2步：创建 scms 数据库
--   ⚠ 低版本 openGauss 不支持 DBCOMPATIBILITY 参数
--   仅使用 ENCODING 保证中文字符存储，PG 模式为默认行为
-- ============================================================
CREATE DATABASE scms
    WITH ENCODING = 'UTF8';

COMMENT ON DATABASE scms IS '学生选课管理系统数据库';

-- ============================================================
-- 第3步：创建应用账号
--   LOGIN 允许连接，CREATEDB 可选（用于实验导入导出）
--   密码必须满足复杂度：8位+大小写+数字+特殊字符
-- ============================================================
CREATE USER scms_user
    WITH PASSWORD 'Scms@123456'
    LOGIN
    CREATEDB;

COMMENT ON ROLE scms_user IS '选课系统应用账号';

-- ============================================================
-- 第4步：数据库级授权（对刚创建的 scms 库）
-- ============================================================
GRANT ALL PRIVILEGES ON DATABASE scms TO scms_user;

-- ============================================================
-- 第5步：schema 级授权（需连接 scms 库执行）
--   ⚠ gsql 中 \c 切换数据库时，若上一步失败会中断
--   建议分两步执行：先运行完以上内容，再手动执行第5步
-- ============================================================

-- 切换连接到 scms（如果当前脚本在 postgres 库）
\c scms

-- public schema 所有权授 scms_user
GRANT ALL ON SCHEMA public TO scms_user;

-- 未来在 public 自动创建的表和序列也默认授权 scms_user
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO scms_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON SEQUENCES TO scms_user;

-- ============================================================
-- 认证配置说明（pg_hba.conf）
-- ============================================================
-- 修改 $GAUSSHOME/data/pg_hba.conf，将 IPv4 行的 sha256 改为 md5：
--     host    all    all    127.0.0.1/32    md5
-- 重载：gsql -d postgres -c "SELECT pg_reload_conf();"

-- ============================================================
-- 验证连接
-- ============================================================
--   gsql -d scms -p 5432 -U scms_user -W
--   输入密码 Scms@123456 成功后，继续执行 01_schema.sql 和 02_init_data.sql
-- ============================================================
