package com.scms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.scms.entity.SysPermission;

import java.util.List;

/**
 * 权限菜单 Service
 *
 * @author SCMS
 */
public interface SysPermissionService extends IService<SysPermission> {

    /** 查询某角色可见菜单 */
    List<SysPermission> selectByRole(String role);
}
