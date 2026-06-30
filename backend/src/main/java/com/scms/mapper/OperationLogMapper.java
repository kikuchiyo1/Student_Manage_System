package com.scms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.scms.entity.OperationLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 操作日志 Mapper
 *
 * @author SCMS
 */
@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {

    /**
     * 统计各风险等级日志数量
     */
    @Select("SELECT risk_level AS riskLevel, COUNT(*) AS cnt " +
            "FROM operation_log WHERE create_time >= NOW() - INTERVAL '30 day' " +
            "GROUP BY risk_level")
    List<Map<String, Object>> statRiskLevel();

    /**
     * 查询高风险日志
     */
    @Select("SELECT * FROM operation_log WHERE risk_level IN ('HIGH','MEDIUM') " +
            "ORDER BY create_time DESC LIMIT #{limit}")
    List<OperationLog> selectHighRisk(@Param("limit") int limit);
}
