package com.scms.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 成绩统计视图对象（AI学情分析用）
 *
 * @author SCMS
 */
@Data
public class ScoreStatVO {

    private Long total;
    private Long excellent;
    private Long good;
    private Long medium;
    private Long pass;
    private Long fail;
    private BigDecimal avgScore;
    private BigDecimal maxScore;
    private BigDecimal minScore;

    /** 优秀率(%) */
    public double getExcellentRate() {
        return total == null || total == 0 ? 0 : excellent * 100.0 / total;
    }

    /** 及格率(%) */
    public double getPassRate() {
        if (total == null || total == 0) {
            return 0;
        }
        long passed = excellent + good + medium + pass;
        return passed * 100.0 / total;
    }

    /** 挂科率(%) */
    public double getFailRate() {
        return total == null || total == 0 ? 0 : fail * 100.0 / total;
    }
}
