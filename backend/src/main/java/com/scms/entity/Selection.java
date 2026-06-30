package com.scms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 选课成绩实体
 *
 * @author SCMS
 */
@Data
@TableName("selection")
public class Selection {

    @TableId(type = IdType.AUTO)
    private Long selectionId;

    private Long studentId;

    private Long courseId;

    private LocalDateTime selectTime;

    /** 成绩，NULL表示未录入 */
    private BigDecimal score;

    private LocalDateTime scoreTime;

    /** SELECTED/FINISHED/DROPPED */
    private String status;

    private String semester;

    @TableLogic
    private Integer deleted;
}
