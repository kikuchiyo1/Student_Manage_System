package com.scms;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 学生选课管理系统启动类
 *
 * @author SCMS
 */
@SpringBootApplication
@MapperScan("com.scms.mapper")
public class ScmsApplication {

    public static void main(String[] args) {
        SpringApplication.run(ScmsApplication.class, args);
        System.out.println("\n" +
                "========================================\n" +
                "  学生选课管理系统(SCMS) 启动成功!\n" +
                "  访问地址: http://localhost:8080/api\n" +
                "  适配数据库: openGauss\n" +
                "========================================\n");
    }
}
