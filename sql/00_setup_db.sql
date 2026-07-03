-- ============================================================
-- openGauss 数据库部署脚本 — 兼容 openGauss 2.x/3.x/5.0
-- 用途：创建 scms_user 应用账号 + 授权（直接使用 postgres 库，不新建数据库）
-- 执行：gsql -d postgres -p 26000 -U kikuchiyo -W -f sql/00_setup_db.sql
-- ⚠ 本脚本使用 kikuchiyo 作为管理员执行，需确保该用户有创建角色的权限
--   如无权限，请用超级管理员（postgres）执行
-- ============================================================

-- ============================================================
-- 第1步：清理已存在的角色（仅当 scms_user 已存在时才执行）
--   使用 DO 块兼容 IDEA 直接执行，首次运行自动跳过清理
-- ============================================================
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'scms_user') THEN
        REVOKE ALL ON SCHEMA public FROM scms_user;
        REASSIGN OWNED BY scms_user TO kikuchiyo;
        DROP OWNED BY scms_user CASCADE;
        DROP USER scms_user;
        RAISE NOTICE '已清理旧用户 scms_user';
    ELSE
        RAISE NOTICE 'scms_user 不存在，跳过清理';
    END IF;
END $$;

-- ============================================================
-- 第2步：创建应用账号
--   LOGIN 允许连接，CREATEDB 可选（用于实验导入导出）
--   密码必须满足复杂度：8位+大小写+数字+特殊字符
-- ============================================================
CREATE USER scms_user
    WITH PASSWORD 'Scms@123456'
    LOGIN
    CREATEDB;

COMMENT ON ROLE scms_user IS '选课系统应用账号';

-- ============================================================
-- 第3步：数据库级授权
-- ============================================================
GRANT ALL PRIVILEGES ON DATABASE postgres TO scms_user;

-- ============================================================
-- 第4步：schema 级授权（直接在当前 postgres 库执行）
-- ============================================================
GRANT ALL ON SCHEMA public TO scms_user;

-- 未来在 public 自动创建的表和序列也默认授权 scms_user
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO scms_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON SEQUENCES TO scms_user;

-- ============================================================
-- 认证配置说明（pg_hba.conf）
-- ============================================================
-- 修改 $GAUSSHOME/data/pg_hba.conf，将 IPv4 行的 sha256 改为 md5：
--     host    all    all    192.168.48.128/32    md5
-- 重载：gsql -d postgres -p 26000 -U kikuchiyo -c "SELECT pg_reload_conf();"

-- ============================================================
-- 验证连接
-- ============================================================
--   gsql -d postgres -p 26000 -U scms_user -W
--   输入密码 Scms@123456 成功后，继续执行 01_schema.sql 和 02_init_data.sql
-- ============================================================
