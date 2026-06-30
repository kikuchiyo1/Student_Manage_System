# openGauss 数据库安装部署教程

## 一、环境要求

| 项目 | 要求 |
|------|------|
| 操作系统 | Linux（CentOS 7+/openEuler 22.03+）或 Windows 10+ |
| openGauss 版本 | 5.0 或更高（兼容本系统） |
| 硬件 | 内存 ≥ 4GB，磁盘 ≥ 10GB |
| 端口 | 默认 5432（确保未被占用） |
| 管理员 | **社区版/轻量化安装 = postgres**；企业版 = omm。下文命令以 postgres 为例 |

> ⚠ **重要**：如果你的环境超级管理员是 `omm`（企业版），请将下文所有 `-U postgres` 替换为 `-U omm`。

## 二、安装步骤

### 2.1 Linux 一键安装（推荐）

```bash
# 1. 下载 openGauss（以 5.0.0 为例）
wget https://opengauss.obs.cn-south-1.myhuaweicloud.com/5.0.0/x86_openEuler/openGauss-5.0.0-openEuler-64bit-all.tar.gz

# 2. 解压
tar -zxvf openGauss-5.0.0-openEuler-64bit-all.tar.gz

# 3. 安装（根据你的系统选择对应包）
# openEuler：
cd openGauss-5.0.0-openEuler-64bit
sh install.sh

# 4. 初始化数据库集群
gs_initdb -D /opt/huawei/install/data/dn -U omm -W 'Bigdata@123' --nodename='primary'

# 5. 启动数据库
gs_ctl start -D /opt/huawei/install/data/dn
```

### 2.2 Windows 安装

1. 从华为云官网下载 Windows 版 openGauss 安装包
2. 双击安装程序，按向导完成安装
3. 安装完成后设置管理员账号密码

### 2.3 验证安装

```bash
# 使用 gsql 连接测试
gsql -d postgres -p 5432 -U postgres -W
# 输入安装时设置的密码

# 查看数据库列表
\l

# 退出
\q
```

## 三、⚠️ 关键步骤：pg_hba.conf 认证配置

**这是最常见报错的根源** —— 如果跳过此步骤，应用将报错：
```
org.postgresql.util.PSQLException: 用户scms_user密码验证失败
```

### 3.1 问题原因

openGauss 安装后**默认使用 SHA256 加密认证**，而 PostgreSQL JDBC 驱动（本项目使用的驱动）**仅支持 md5 / scram-sha-256 认证**。两者不匹配导致密码验证永远失败。

### 3.2 修复方法

```bash
# 1. 定位 pg_hba.conf 配置文件
#    通常在 $GAUSSHOME/data/ 目录下
#    Linux: /opt/huawei/install/data/dn/pg_hba.conf
#    Windows: {安装目录}\data\pg_hba.conf

# 2. 编辑 pg_hba.conf，找到 IPv4 连接规则（约第 80 行）：
#    原始:
#      host    all    all    127.0.0.1/32    sha256
#    修改为:
#      host    all    all    127.0.0.1/32    md5
#
#    如果需要从其他机器连接，同样修改对应规则

# 3. 保存后重载数据库配置（无需重启）
gsql -d postgres -p 5432 -U postgres -c "SELECT pg_reload_conf();"

# 4. 验证配置生效
gsql -d postgres -p 5432 -U postgres -c "SHOW password_encryption_type;"
```

### 3.3 快速检查：如果还是连不上

```bash
# 1. 先用 gsql 测试能否以 scms_user 连接
gsql -d scms -p 5432 -U scms_user -W
# 输入 Scms@123456，看是否成功

# 2. 如果 gsql 成功但 JDBC 失败，说明 pg_hba.conf 还没改对
#    确保 scms_user 对应的认证方法不是 sha256

# 3. 查看当前认证配置
cat $GAUSSHOME/data/pg_hba.conf | grep -v "^#" | grep -v "^$"
```

## 四、创建业务数据库

**推荐：分步手动执行**（因为 `\c` 在批量模式下的行为因 gsql 版本而异）

```bash
# 步骤1：先以超级管理员身份建库建用户（不包含 \c 切换）
gsql -d postgres -p 5432 -U postgres -f sql/00_setup_db.sql

# 如果步骤1中途报错（比如 \c 切换失败），继续步骤1.5：
# 手动以超级管理员身份连 scms 库执行授权
gsql -d scms -p 5432 -U postgres <<EOF
GRANT ALL ON SCHEMA public TO scms_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO scms_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON SEQUENCES TO scms_user;
EOF

# 步骤2：以 scms_user 身份建表
gsql -d scms -p 5432 -U scms_user -f sql/01_schema.sql

# 步骤3：以 scms_user 身份初始化数据
gsql -d scms -p 5432 -U scms_user -f sql/02_init_data.sql
```

## 五、手动执行（分步，最稳妥）

```sql
-- === 以超级管理员身份连接 postgres 库执行 ===

-- 1. 创建 scms 数据库
CREATE DATABASE scms
    WITH ENCODING = 'UTF8'
         DBCOMPATIBILITY = 'PG';

-- 2. 创建 scms_user 应用账号
CREATE USER scms_user WITH PASSWORD 'Scms@123456' LOGIN;

-- 3. 授权数据库
GRANT ALL PRIVILEGES ON DATABASE scms TO scms_user;

-- === 退出，以 scms_user 身份连接 scms 库，执行 ===

-- 4. 授权 schema（必须在 scms 库内执行）
GRANT ALL ON SCHEMA public TO scms_user;

-- 5. 执行建表脚本 01_schema.sql
-- 6. 执行初始化数据脚本 02_init_data.sql
```

## 六、常见故障排查

| 错误信息 | 原因 | 解决 |
|----------|------|------|
| `用户XXX密码验证失败` | pg_hba.conf 认证方式 = sha256 | 改为 md5 并重载 |
| `数据库XXX不存在` | 未创建 scms 库 | 执行 00_setup_db.sql |
| `relation XXX does not exist` | 未建表或 schema 权限不足 | 检查是否以 scms_user 执行了建表脚本 |
| `permission denied for schema public` | 未授权 public schema | 以管理员执行 GRANT ALL ON SCHEMA public |
| `too many clients already` | 连接数超限 | 调整 max-active 参数或增加 max_connections |
| `Connection refused` | openGauss 未启动或端口错 | gs_ctl status 检查状态 |

## 七、数据备份与恢复

```bash
# 备份 scms 数据库
gs_dump -d scms -p 5432 -U scms_user -f scms_backup.sql -W

# 恢复数据
gsql -d scms -p 5432 -U scms_user -f scms_backup.sql -W
```
