package com.scms.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.scms.common.Result;
import com.scms.entity.Course;
import com.scms.service.CourseService;
import com.scms.vo.CourseVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 课程管理 Controller
 *
 * @author SCMS
 */
@RestController
@RequestMapping("/courses")
public class CourseController {

    @Autowired
    private CourseService courseService;

    /**
     * 分页查询课程（关联教师名）
     */
    @GetMapping("/page")
    public Result<IPage<CourseVO>> page(@RequestParam(defaultValue = "1") Integer current,
                                        @RequestParam(defaultValue = "10") Integer size,
                                        @RequestParam(required = false) String keyword,
                                        @RequestParam(required = false) Long teacherId,
                                        @RequestParam(required = false) String status) {
        return Result.success(courseService.selectCoursePage(current, size, keyword, teacherId, status));
    }

    @GetMapping
    public Result<?> list() {
        return Result.success(courseService.list());
    }

    @GetMapping("/{id}")
    public Result<CourseVO> getById(@PathVariable Long id) {
        return Result.success(courseService.selectCourseDetail(id));
    }

    @PostMapping
    public Result<Void> save(@RequestBody Course course) {
        courseService.save(course);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Course course) {
        courseService.updateById(course);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        courseService.removeById(id);
        return Result.success();
    }

    /**
     * 查询某教师的授课课程
     */
    @GetMapping("/teacher/{teacherId}")
    public Result<?> listByTeacher(@PathVariable Long teacherId) {
        return Result.success(courseService.selectByTeacherId(teacherId));
    }
}
