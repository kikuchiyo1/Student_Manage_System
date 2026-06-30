package com.scms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.scms.entity.OperationLog;
import com.scms.mapper.OperationLogMapper;
import com.scms.service.OperationLogService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 操作日志 Service 实现
 *
 * @author SCMS
 */
@Service
public class OperationLogServiceImpl extends ServiceImpl<OperationLogMapper, OperationLog> implements OperationLogService {

    @Override
    public void log(Long userId, String username, String role, String operation, String ip, String riskLevel) {
        OperationLog log = new OperationLog();
        log.setUserId(userId);
        log.setUsername(username);
        log.setRole(role);
        log.setOperation(operation);
        log.setIp(ip);
        log.setRiskLevel(riskLevel == null ? "NORMAL" : riskLevel);
        log.setCreateTime(LocalDateTime.now());
        this.save(log);
    }

    @Override
    public List<Map<String, Object>> statRiskLevel() {
        return baseMapper.statRiskLevel();
    }

    @Override
    public List<OperationLog> selectHighRisk(int limit) {
        return baseMapper.selectHighRisk(limit);
    }
}
