package com.ycl.timetrack.service.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ycl.timetrack.service.common.BaseEntity;
import lombok.*;
import java.io.Serializable;

/**
 * Description: 目标实体
 * Author: ycl
 * Date: 2026-06-25
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName(value = "goal", autoResultMap = true)
public class Goal extends BaseEntity implements Serializable {

    /** 目标主键ID */
    @TableId(value = "goal_id", type = IdType.ASSIGN_ID)
    private Long goalId;

    /** 所属用户ID */
    private Long userId;

    /** 目标名称 */
    private String name;

    /** 图标标识，如 menu_book / fitness_center */
    private String icon;

    /** 主题颜色，如 #66BB6A */
    private String color;

    /** 目标状态：0进行中 1已完成 2暂停 */
    private Integer status;

    /** 打卡频率：0每天 1工作日 2自定义 */
    private Integer frequency;

    /** 自定义打卡日（JSON数组，如 [1,3,5] 表示周一三五） */
    private String customDays;

    /** 当前目标连续打卡天数 */
    private Integer streak;

    /** 该目标累计打卡次数 */
    private Integer totalCount;
}
