package com.scms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.scms.common.Constants;
import com.scms.entity.SysPermission;
import com.scms.entity.SysUser;
import com.scms.entity.Student;
import com.scms.entity.Teacher;
import com.scms.mapper.SysUserMapper;
import com.scms.service.OperationLogService;
import com.scms.service.StudentService;
import com.scms.service.SysPermissionService;
import com.scms.service.SysUserService;
import com.scms.service.TeacherService;
import com.scms.util.JwtUtil;
import com.scms.vo.LoginVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 系统用户 Service 实现：登录认证、用户管理
 *
 * @author SCMS
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private SysPermissionService permissionService;
    @Autowired
    private StudentService studentService;
    @Autowired
    private TeacherService teacherService;
    @Autowired
    private OperationLogService operationLogService;

    @Override
    public LoginVO login(String username, String password) {
        // 1. 根据用户名查询用户
        SysUser user = this.getOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username));
        if (user == null) {
            throw new RuntimeException("用户名不存在");
        }
        if (user.getDeleted() != null && user.getDeleted() == 1) {
            throw new RuntimeException("该账号已被注销");
        }
        // 2. 校验密码（教学项目明文比对，生产应加密）
        if (!password.equals(user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        // 3. 校验状态
        if ("DISABLED".equals(user.getStatus())) {
            throw new RuntimeException("该账号已被禁用，请联系管理员");
        }
        // 4. 生成 JWT token
        String token = jwtUtil.generateToken(user.getUserId(), user.getUsername(), user.getRole());
        // 5. 查询业务ID（学生/教师）
        Long bizId = null;
        if (Constants.ROLE_STUDENT.equals(user.getRole())) {
            Student student = studentService.selectByUserId(user.getUserId());
            bizId = student == null ? null : student.getStudentId();
        } else if (Constants.ROLE_TEACHER.equals(user.getRole())) {
            Teacher teacher = teacherService.selectByUserId(user.getUserId());
            bizId = teacher == null ? null : teacher.getTeacherId();
        }
        // 6. 查询菜单权限
        List<SysPermission> menus = permissionService.selectByRole(user.getRole());
        // 7. 记录登录日志
        operationLogService.log(user.getUserId(), user.getUsername(), user.getRole(),
                "登录系统", getClientIp(), "NORMAL");
        // 8. 组装返回
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUserId(user.getUserId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setRole(user.getRole());
        vo.setBizId(bizId);
        vo.setMenus(menus);
        return vo;
    }

    @Override
    public boolean resetPassword(Long userId, String newPassword) {
        SysUser user = this.getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setPassword(newPassword);
        return this.updateById(user);
    }

    private String getClientIp() {
        try {
            HttpServletRequest request = com.scms.common.ContextUtil.getRequest();
            if (request == null) {
                return "unknown";
            }
            String ip = request.getHeader("X-Forwarded-For");
            if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getRemoteAddr();
            }
            return ip;
        } catch (Exception e) {
            return "unknown";
        }
    }
}
