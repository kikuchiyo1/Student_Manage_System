package com.scms.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.scms.entity.Student;
import com.scms.vo.StudentVO;

/**
 * 学生 Service
 *
 * @author SCMS
 */
public interface StudentService extends IService<Student> {

    /** 分页查询学生（关联班级名） */
    IPage<StudentVO> selectStudentPage(Integer current, Integer size, String keyword, Long classId);

    /** 根据用户ID查询学生 */
    Student selectByUserId(Long userId);
}
