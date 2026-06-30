package com.scms.controller;

import com.scms.common.Constants;
import com.scms.common.Result;
import com.scms.entity.SysUser;
import com.scms.entity.Teacher;
import com.scms.service.SysUserService;
import com.scms.service.TeacherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 教师管理 Controller
 *
 * @author SCMS
 */
@RestController
@RequestMapping("/teachers")
public class TeacherController {

    @Autowired
    private TeacherService teacherService;
    @Autowired
    private SysUserService userService;

    @GetMapping
    public Result<?> list() {
        return Result.success(teacherService.list());
    }

    @GetMapping("/{id}")
    public Result<Teacher> getById(@PathVariable Long id) {
        return Result.success(teacherService.getById(id));
    }

    /**
     * 新增教师（同时创建账号，账号=工号，默认密码123456）
     */
    @PostMapping
    public Result<Void> save(@RequestBody Teacher teacher) {
        SysUser user = new SysUser();
        user.setUsername(teacher.getTeacherNo());
        user.setPassword("123456");
        user.setRole(Constants.ROLE_TEACHER);
        user.setRealName(teacher.getName());
        user.setStatus("ACTIVE");
        userService.save(user);
        teacher.setUserId(user.getUserId());
        teacherService.save(teacher);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Teacher teacher) {
        teacherService.updateById(teacher);
        if (teacher.getUserId() != null) {
            SysUser user = userService.getById(teacher.getUserId());
            if (user != null) {
                user.setRealName(teacher.getName());
                userService.updateById(user);
            }
        }
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        teacherService.removeById(id);
        return Result.success();
    }

    /**
     * 教师查看自己信息（按登录用户ID）
     */
    @GetMapping("/me")
    public Result<Teacher> me(@RequestParam Long userId) {
        return Result.success(teacherService.selectByUserId(userId));
    }
}
