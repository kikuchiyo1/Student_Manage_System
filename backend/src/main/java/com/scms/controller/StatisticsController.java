package com.scms.controller;

import com.scms.common.Result;
import com.scms.entity.Student;
import com.scms.entity.Teacher;
import com.scms.entity.Course;
import com.scms.service.StudentService;
import com.scms.service.TeacherService;
import com.scms.service.CourseService;
import com.scms.service.SelectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 数据统计 Controller（管理员/通用看板）
 *
 * @author SCMS
 */
@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    @Autowired
    private StudentService studentService;
    @Autowired
    private TeacherService teacherService;
    @Autowired
    private CourseService courseService;
    @Autowired
    private SelectionService selectionService;

    /**
     * 全局总览（学生数、教师数、课程数）
     */
    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        Map<String, Object> data = new HashMap<>(8);
        data.put("studentCount", studentService.count());
        data.put("teacherCount", teacherService.count());
        data.put("courseCount", courseService.count());
        data.put("selectionCount", selectionService.count());
        return Result.success(data);
    }

    /**
     * 全校选课热度统计（按已选人数降序）
     */
    @GetMapping("/course-selection")
    public Result<?> courseSelection() {
        return Result.success(((com.scms.mapper.SelectionMapper) selectionService.getBaseMapper()).statCourseSelection());
    }
}
