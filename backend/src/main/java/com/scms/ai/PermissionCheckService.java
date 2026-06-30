package com.scms.ai;

import com.scms.entity.OperationLog;
import com.scms.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * AI 智能权限校验服务（管理员端）
 * <p>
 * 基于用户操作行为，智能识别越权操作、异常登录、批量数据篡改风险，
 * 实时拦截并记录日志，提升系统安全性。
 *
 * @author SCMS
 */
@Service
public class PermissionCheckService {

    @Autowired
    private OperationLogService operationLogService;

    /** 学生/教师不应执行的敏感操作关键字 */
    private static final String[] SENSITIVE_OPS = {"删除", "批量修改", "批量删除", "权限配置", "重置密码", "禁用账号"};

    /**
     * 智能权限与行为风险分析
     */
    public Map<String, Object> check() {
        List<OperationLog> logs = operationLogService.list();
        List<Map<String, Object>> risks = new ArrayList<>();

        // 1. 越权操作检测：非管理员执行敏感操作
        for (OperationLog log : logs) {
            if (!"ADMIN".equals(log.getRole()) && log.getOperation() != null) {
                for (String op : SENSITIVE_OPS) {
                    if (log.getOperation().contains(op)) {
                        Map<String, Object> r = new LinkedHashMap<>();
                        r.put("type", "越权操作");
                        r.put("level", "高");
                        r.put("user", log.getUsername());
                        r.put("role", log.getRole());
                        r.put("operation", log.getOperation());
                        r.put("time", log.getCreateTime());
                        r.put("desc", "角色[" + log.getRole() + "]用户[" + log.getUsername() + "]执行了敏感操作：" + log.getOperation());
                        r.put("suggestion", "核查权限配置，限制非管理员的敏感操作权限");
                        risks.add(r);
                        break;
                    }
                }
            }
        }

        // 2. 异常登录检测：同账号多IP登录
        Map<String, Set<String>> userIpMap = new HashMap<>();
        Map<String, List<OperationLog>> loginMap = new HashMap<>();
        for (OperationLog log : logs) {
            if (log.getOperation() != null && log.getOperation().contains("登录") && log.getUsername() != null) {
                userIpMap.computeIfAbsent(log.getUsername(), k -> new HashSet<>()).add(log.getIp());
                loginMap.computeIfAbsent(log.getUsername(), k -> new ArrayList<>()).add(log);
            }
        }
        for (Map.Entry<String, Set<String>> entry : userIpMap.entrySet()) {
            if (entry.getValue().size() > 1) {
                Map<String, Object> r = new LinkedHashMap<>();
                r.put("type", "异常登录");
                r.put("level", "中");
                r.put("user", entry.getKey());
                r.put("ips", entry.getValue());
                r.put("desc", "账号[" + entry.getKey() + "]在多个IP地址登录：" + entry.getValue());
                r.put("suggestion", "确认是否账号泄露，必要时强制下线并修改密码");
                risks.add(r);
            }
        }

        // 3. 批量数据篡改：操作含"批量"
        for (OperationLog log : logs) {
            if (log.getOperation() != null && log.getOperation().contains("批量")) {
                Map<String, Object> r = new LinkedHashMap<>();
                r.put("type", "批量操作");
                r.put("level", "中");
                r.put("user", log.getUsername());
                r.put("role", log.getRole());
                r.put("operation", log.getOperation());
                r.put("time", log.getCreateTime());
                r.put("desc", "检测到批量操作：" + log.getOperation() + "（执行人：" + log.getUsername() + "）");
                r.put("suggestion", "确认批量操作经授权，记录留痕以便审计");
                risks.add(r);
            }
        }

        // 4. 高风险等级日志直接标记
        List<OperationLog> highRiskLogs = operationLogService.selectHighRisk(20);
        for (OperationLog log : highRiskLogs) {
            if ("HIGH".equals(log.getRiskLevel())) {
                boolean exists = risks.stream().anyMatch(r -> log.getOperation() != null && log.getOperation().equals(r.get("operation")));
                if (!exists) {
                    Map<String, Object> r = new LinkedHashMap<>();
                    r.put("type", "高风险行为");
                    r.put("level", "高");
                    r.put("user", log.getUsername());
                    r.put("role", log.getRole());
                    r.put("operation", log.getOperation());
                    r.put("time", log.getCreateTime());
                    r.put("desc", "系统标记的高风险操作：" + log.getOperation());
                    r.put("suggestion", "立即核查该操作合法性");
                    risks.add(r);
                }
            }
        }

        // 汇总
        long highCount = risks.stream().filter(r -> "高".equals(r.get("level"))).count();
        long midCount = risks.stream().filter(r -> "中".equals(r.get("level"))).count();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalRisks", risks.size());
        result.put("highCount", highCount);
        result.put("mediumCount", midCount);
        result.put("risks", risks);
        result.put("summary", risks.isEmpty()
                ? "系统运行安全，未检测到权限与行为风险。"
                : "共检测到 " + risks.size() + " 项风险事件（高危" + highCount + "，中危" + midCount + "），建议及时处置。");
        return result;
    }
}
