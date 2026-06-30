package com.scms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 操作日志实体
 *
 * @author SCMS
 */
@Data
@TableName("operation_log")
public class OperationLog {

    @TableId(type = IdType.AUTO)
    private Long logId;

    private Long userId;

    private String username;

    private String role;

    private String operation;

    private String ip;

    /** NORMAL/LOW/MEDIUM/HIGH */
    private String riskLevel;

    private LocalDateTime createTime;
}
