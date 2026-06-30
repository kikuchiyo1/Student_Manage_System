package com.scms.vo;

import com.scms.entity.Student;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 学生视图对象（含班级名）
 *
 * @author SCMS
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class StudentVO extends Student {

    /** 班级名称 */
    private String className;
}
