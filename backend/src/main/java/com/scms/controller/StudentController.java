package com.scms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.scms.common.Constants;
import com.scms.common.Result;
import com.scms.entity.Student;
import com.scms.entity.SysUser;
import com.scms.service.StudentService;
import com.scms.service.SysUserService;
import com.scms.vo.StudentVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 学生管理 Controller（管理员管理 / 学生查看个人信息）
 *
 * @author SCMS
 */
@RestController
@RequestMapping("/students")
public class StudentController {

    @Autowired
    private StudentService studentService;
    @Autowired
    private SysUserService userService;

    /**
     * 分页查询学生（关联班级名）
     */
    @GetMapping("/page")
    public Result<IPage<StudentVO>> page(@RequestParam(defaultValue = "1") Integer current,
                                         @RequestParam(defaultValue = "10") Integer size,
                                         @RequestParam(required = false) String keyword,
                                         @RequestParam(required = false) Long classId) {
        return Result.success(studentService.selectStudentPage(current, size, keyword, classId));
    }

    /**
     * 查询全部学生（下拉用）
     */
    @GetMapping
    public Result<?> list() {
        return Result.success(studentService.list());
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/{id}")
    public Result<Student> getById(@PathVariable Long id) {
        return Result.success(studentService.getById(id));
    }

    /**
     * 新增学生（同时创建登录账号，账号=学号，默认密码123456）
     */
    @PostMapping
    public Result<Void> save(@RequestBody Student student) {
        // 1. 创建系统用户
        SysUser user = new SysUser();
        user.setUsername(student.getStudentNo());
        user.setPassword("123456");
        user.setRole(Constants.ROLE_STUDENT);
        user.setRealName(student.getName());
        user.setStatus("ACTIVE");
        userService.save(user);
        // 2. 创建学生记录
        student.setUserId(user.getUserId());
        studentService.save(student);
        return Result.success();
    }

    /**
     * 修改学生
     */
    @PutMapping
    public Result<Void> update(@RequestBody Student student) {
        studentService.updateById(student);
        // 同步更新账号真实姓名
        if (student.getUserId() != null) {
            SysUser user = userService.getById(student.getUserId());
            if (user != null) {
                user.setRealName(student.getName());
                userService.updateById(user);
            }
        }
        return Result.success();
    }

    /**
     * 删除学生（逻辑删除）
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        studentService.removeById(id);
        return Result.success();
    }

    /**
     * 学生查看自己的个人信息（按登录用户ID）
     */
    @GetMapping("/me")
    public Result<Student> me(@RequestParam Long userId) {
        return Result.success(studentService.selectByUserId(userId));
    }
}
