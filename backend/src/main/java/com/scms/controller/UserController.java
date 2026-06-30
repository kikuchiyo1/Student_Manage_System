package com.scms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.scms.common.Result;
import com.scms.entity.SysUser;
import com.scms.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户账号管理 Controller（管理员管理账号、重置密码、启停）
 *
 * @author SCMS
 */
@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private SysUserService userService;

    /**
     * 分页查询用户
     */
    @GetMapping("/page")
    public Result<?> page(@RequestParam(defaultValue = "1") Integer current,
                          @RequestParam(defaultValue = "10") Integer size,
                          @RequestParam(required = false) String keyword,
                          @RequestParam(required = false) String role) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(SysUser::getUsername, keyword).or().like(SysUser::getRealName, keyword);
        }
        if (role != null && !role.isEmpty()) {
            wrapper.eq(SysUser::getRole, role);
        }
        wrapper.orderByDesc(SysUser::getUserId);
        return Result.success(userService.page(new Page<>(current, size), wrapper));
    }

    /**
     * 重置密码
     */
    @PutMapping("/reset-password")
    public Result<Void> resetPassword(@RequestBody Map<String, Object> params) {
        Long userId = Long.valueOf(params.get("userId").toString());
        String newPassword = params.getOrDefault("password", "123456").toString();
        userService.resetPassword(userId, newPassword);
        return Result.success("密码重置成功", null);
    }

    /**
     * 启用/禁用账号
     */
    @PutMapping("/status")
    public Result<Void> updateStatus(@RequestBody Map<String, Object> params) {
        Long userId = Long.valueOf(params.get("userId").toString());
        String status = params.get("status").toString();
        SysUser user = userService.getById(userId);
        user.setStatus(status);
        userService.updateById(user);
        return Result.success();
    }
}
