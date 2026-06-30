package com.scms.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.scms.common.Result;
import com.scms.entity.Selection;
import com.scms.service.SelectionService;
import com.scms.vo.SelectionVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 选课 Controller：选课、退选、选课名单查询
 *
 * @author SCMS
 */
@RestController
@RequestMapping("/selections")
public class SelectionController {

    @Autowired
    private SelectionService selectionService;

    /**
     * 学生选课
     */
    @PostMapping("/select")
    public Result<Selection> select(@RequestBody Map<String, Long> params) {
        Long studentId = params.get("studentId");
        Long courseId = params.get("courseId");
        return Result.success("选课成功", selectionService.selectCourse(studentId, courseId));
    }

    /**
     * 退选
     */
    @PostMapping("/drop")
    public Result<Void> drop(@RequestBody Map<String, Long> params) {
        selectionService.dropCourse(params.get("selectionId"));
        return Result.success("退选成功", null);
    }

    /**
     * 学生选课列表（含课程信息）
     */
    @GetMapping("/student/{studentId}")
    public Result<?> listByStudent(@PathVariable Long studentId) {
        return Result.success(selectionService.selectByStudentId(studentId));
    }

    /**
     * 课程选课名单（含学生信息与成绩）
     */
    @GetMapping("/course/{courseId}")
    public Result<?> listByCourse(@PathVariable Long courseId) {
        return Result.success(selectionService.selectByCourseId(courseId));
    }

    /**
     * 分页查询选课记录
     */
    @GetMapping("/page")
    public Result<IPage<SelectionVO>> page(@RequestParam(defaultValue = "1") Integer current,
                                           @RequestParam(defaultValue = "10") Integer size,
                                           @RequestParam(required = false) Long studentId,
                                           @RequestParam(required = false) Long courseId,
                                           @RequestParam(required = false) String status,
                                           @RequestParam(required = false) String semester) {
        return Result.success(selectionService.selectSelectionPage(current, size, studentId, courseId, status, semester));
    }
}
