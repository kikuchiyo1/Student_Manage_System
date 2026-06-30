package com.scms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.scms.entity.OperationLog;

import java.util.List;
import java.util.Map;

/**
 * 操作日志 Service
 *
 * @author SCMS
 */
public interface OperationLogService extends IService<OperationLog> {

    /** 记录操作日志 */
    void log(Long userId, String username, String role, String operation, String ip, String riskLevel);

    /** 统计各风险等级数量 */
    List<Map<String, Object>> statRiskLevel();

    /** 查询高风险日志 */
    List<OperationLog> selectHighRisk(int limit);
}
