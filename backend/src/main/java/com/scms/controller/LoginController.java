package com.scms.controller;

import com.scms.common.Constants;
import com.scms.common.ContextUtil;
import com.scms.common.Result;
import com.scms.entity.SysPermission;
import com.scms.entity.SysUser;
import com.scms.entity.Student;
import com.scms.entity.Teacher;
import com.scms.service.SysPermissionService;
import com.scms.service.SysUserService;
import com.scms.service.StudentService;
import com.scms.service.TeacherService;
import com.scms.vo.LoginVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 登录认证 Controller
 *
 * @author SCMS
 */
@RestController
public class LoginController {

    @Autowired
    private SysUserService userService;
    @Autowired
    private SysPermissionService permissionService;
    @Autowired
    private StudentService studentService;
    @Autowired
    private TeacherService teacherService;

    /**
     * 多角色登录
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");
        LoginVO vo = userService.login(username, password);
        return Result.success("登录成功", vo);
    }

    /**
     * 获取当前登录用户信息（含菜单）
     */
    @GetMapping("/info")
    public Result<Map<String, Object>> info() {
        Long userId = ContextUtil.getCurrentUserId();
        String role = ContextUtil.getCurrentRole();
        SysUser user = userService.getById(userId);
        List<SysPermission> menus = permissionService.selectByRole(role);
        Map<String, Object> data = new HashMap<>(4);
        data.put("userId", userId);
        data.put("username", user.getUsername());
        data.put("realName", user.getRealName());
        data.put("role", role);
        // 业务ID
        if (Constants.ROLE_STUDENT.equals(role)) {
            Student s = studentService.selectByUserId(userId);
            data.put("bizId", s == null ? null : s.getStudentId());
        } else if (Constants.ROLE_TEACHER.equals(role)) {
            Teacher t = teacherService.selectByUserId(userId);
            data.put("bizId", t == null ? null : t.getTeacherId());
        }
        data.put("menus", menus);
        return Result.success(data);
    }

    /**
     * 退出登录
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success();
    }
}
