package com.scms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 课程实体
 *
 * @author SCMS
 */
@Data
@TableName("course")
public class Course {

    @TableId(type = IdType.AUTO)
    private Long courseId;

    private String courseNo;

    private String courseName;

    private BigDecimal credit;

    private Integer hours;

    private Long teacherId;

    private Integer capacity;

    private Integer selectedCount;

    private String semester;

    /** 上课时间，如：周一3-4节 */
    private String courseTime;

    private String location;

    private String description;

    /** 难度等级 1-5 */
    private Integer difficulty;

    /** OPEN/CLOSED */
    private String status;

    @TableLogic
    private Integer deleted;

    private LocalDateTime createTime;
}
