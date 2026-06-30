package com.scms.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.scms.entity.Course;
import com.scms.vo.CourseVO;

import java.util.List;

/**
 * 课程 Service
 *
 * @author SCMS
 */
public interface CourseService extends IService<Course> {

    /** 分页查询课程（关联教师名） */
    IPage<CourseVO> selectCoursePage(Integer current, Integer size, String keyword, Long teacherId, String status);

    /** 课程详情（带教师名） */
    CourseVO selectCourseDetail(Long courseId);

    /** 查询某教师的课程 */
    List<Course> selectByTeacherId(Long teacherId);
}
