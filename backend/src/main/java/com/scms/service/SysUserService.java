package com.scms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.scms.entity.SysUser;
import com.scms.vo.LoginVO;

/**
 * 系统用户 Service
 *
 * @author SCMS
 */
public interface SysUserService extends IService<SysUser> {

    /**
     * 登录认证
     *
     * @param username 用户名
     * @param password 密码
     * @return 登录信息（含token、菜单、业务ID）
     */
    LoginVO login(String username, String password);

    /** 重置密码 */
    boolean resetPassword(Long userId, String newPassword);
}
