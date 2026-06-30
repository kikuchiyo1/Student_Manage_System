package com.scms.vo;

import com.scms.entity.Selection;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 选课成绩视图对象（多表关联）
 *
 * @author SCMS
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SelectionVO extends Selection {

    private String studentNo;
    private String studentName;
    private String gender;
    private String className;

    private String courseNo;
    private String courseName;
    private BigDecimal credit;
    private String courseTime;
    private String location;
    private Integer difficulty;
    private String teacherName;
}
