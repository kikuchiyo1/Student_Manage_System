package com.scms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 学生实体
 *
 * @author SCMS
 */
@Data
@TableName("student")
public class Student {

    @TableId(type = IdType.AUTO)
    private Long studentId;

    private Long userId;

    private String studentNo;

    private String name;

    private String gender;

    private Long classId;

    private String grade;

    private String major;

    private String phone;

    private String email;

    @TableLogic
    private Integer deleted;

    private LocalDateTime createTime;
}
