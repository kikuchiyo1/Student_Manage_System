package com.scms.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.scms.entity.Course;
import com.scms.mapper.CourseMapper;
import com.scms.service.CourseService;
import com.scms.vo.CourseVO;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 课程 Service 实现
 *
 * @author SCMS
 */
@Service
public class CourseServiceImpl extends ServiceImpl<CourseMapper, Course> implements CourseService {

    @Override
    public IPage<CourseVO> selectCoursePage(Integer current, Integer size, String keyword, Long teacherId, String status) {
        Page<CourseVO> page = new Page<>(current == null ? 1 : current, size == null ? 10 : size);
        return baseMapper.selectCoursePage(page, keyword, teacherId, status);
    }

    @Override
    public CourseVO selectCourseDetail(Long courseId) {
        return baseMapper.selectCourseDetail(courseId);
    }

    @Override
    public List<Course> selectByTeacherId(Long teacherId) {
        return baseMapper.selectByTeacherId(teacherId);
    }
}
