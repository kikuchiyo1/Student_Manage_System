package com.scms.vo;

import com.scms.entity.Course;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 课程视图对象（含教师名）
 *
 * @author SCMS
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CourseVO extends Course {

    /** 教师姓名 */
    private String teacherName;
}
