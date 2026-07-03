package com.scms.config;

import com.alibaba.druid.DbType;
import com.alibaba.druid.filter.stat.StatFilter;
import com.alibaba.druid.support.http.StatViewServlet;
import com.alibaba.druid.support.http.WebStatFilter;
import com.alibaba.druid.wall.WallConfig;
import com.alibaba.druid.wall.WallFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.*;

/**
 * Druid 数据源配置：适配 openGauss/PostgreSQL
 * <p>
 * 关键修复：
 * 1. WallFilter 必须显式设置 dbType（← 空指针根因），否则 dbType==null → NPE
 * 2. openGauss 走 PG 协议，dbType 设为 DbType.postgresql
 * 3. StatFilter 同样设置 dbType 避免潜在统计异常
 * 4. 包含 SQL 监控、防火墙、监控页面
 *
 * @author SCMS
 */
@Configuration
public class DruidConfig {

    /**
     * SQL 防火墙过滤器（先创建，被 druidDataSource 方法参数注入）
     * ⚠️ 必须显式设置 dbType，否则 Druid 无法自动识别 openGauss → dbType=null → NPE
     */
    @Bean
    public WallFilter wallFilter() {
        WallConfig wallConfig = new WallConfig();
        // 允许多语句执行（建表脚本批量执行需要）
        wallConfig.setMultiStatementAllow(true);
        // 允许 COMMENT 语句（openGauss 注释语法）
        wallConfig.setCommentAllow(true);
        // 允许 NULL 比较
        wallConfig.setNoneBaseStatementAllow(true);
        // 允许 DDL
        wallConfig.setMetadataAllow(true);

        WallFilter wallFilter = new WallFilter();
        wallFilter.setConfig(wallConfig);
        // ★ 关键修复：显式指定数据库类型（openGauss = PostgreSQL 兼容）
        wallFilter.setDbType(DbType.postgresql);
        // 开发模式：记录违规 SQL 但不阻断
        wallFilter.setLogViolation(true);
        wallFilter.setThrowException(false);
        return wallFilter;
    }

    /**
     * SQL 统计过滤器
     */
    @Bean
    public StatFilter statFilter() {
        StatFilter statFilter = new StatFilter();
        // 合并相似 SQL 统计
        statFilter.setMergeSql(true);
        // 慢 SQL 阈值（毫秒）
        statFilter.setSlowSqlMillis(5000);
        statFilter.setDbType(DbType.postgresql);
        return statFilter;
    }

    /**
     * 数据源由 Druid Spring Boot Starter 自动配置
     * （读取 spring.datasource.* + spring.datasource.druid.* 属性）
     * WallFilter 和 StatFilter 作为 @Bean 会被自动拾取注入到 DruidDataSource
     */

    /**
     * Druid 监控页面（访问 http://localhost:8080/api/druid/index.html）
     * 登录账号：admin / admin
     */
    @Bean
    public ServletRegistrationBean<StatViewServlet> statViewServlet() {
        StatViewServlet servlet = new StatViewServlet();
        ServletRegistrationBean<StatViewServlet> bean =
                new ServletRegistrationBean<>(servlet, "/druid/*");
        Map<String, String> initParams = new HashMap<>(4);
        initParams.put("loginUsername", "admin");
        initParams.put("loginPassword", "admin");
        initParams.put("allow", "");
        bean.setInitParameters(initParams);
        return bean;
    }

    /**
     * Druid Web 请求监控过滤器
     */
    @Bean
    public FilterRegistrationBean<WebStatFilter> webStatFilter() {
        FilterRegistrationBean<WebStatFilter> bean = new FilterRegistrationBean<>(new WebStatFilter());
        Map<String, String> initParams = new HashMap<>(4);
        initParams.put("exclusions", "*.js,*.css,/druid/*,*.ico,*.png,*.gif,*.jpg,*.jpeg");
        bean.setInitParameters(initParams);
        bean.setUrlPatterns(Collections.singletonList("/*"));
        return bean;
    }
}
