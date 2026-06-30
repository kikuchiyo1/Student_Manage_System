package com.scms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 权限菜单实体
 *
 * @author SCMS
 */
@Data
@TableName("sys_permission")
public class SysPermission {

    @TableId(type = IdType.AUTO)
    private Long permissionId;

    private String role;

    private String menuName;

    private String path;

    private String icon;

    private Integer sort;

    private Integer visible;
}
