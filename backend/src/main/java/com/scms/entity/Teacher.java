package com.scms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 教师实体
 *
 * @author SCMS
 */
@Data
@TableName("teacher")
public class Teacher {

    @TableId(type = IdType.AUTO)
    private Long teacherId;

    private Long userId;

    private String teacherNo;

    private String name;

    private String gender;

    private String department;

    private String title;

    private String phone;

    private String email;

    @TableLogic
    private Integer deleted;

    private LocalDateTime createTime;
}
