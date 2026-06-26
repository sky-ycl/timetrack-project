package com.ycl.timetrack.service.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ycl.timetrack.service.common.BaseEntity;
import lombok.*;
import java.io.Serializable;

/**
 * Description: 打卡记录实体
 * Author: ycl
 * Date: 2026-06-25
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName(value = "checkin_record", autoResultMap = true)
public class CheckinRecord extends BaseEntity implements Serializable {

    /** 打卡记录主键ID */
    @TableId(value = "checkin_record_id", type = IdType.ASSIGN_ID)
    private Long checkinRecordId;

    /** 打卡用户ID */
    private Long userId;

    /** 关联目标ID（可为空，表示独立打卡） */
    private Long goalId;

    /** 打卡文字内容 */
    private String content;

    /** 今日心情：0开心 1平静 2一般 3疲惫 4低落 */
    private Integer mood;

    /** 图片URL列表（JSON数组，MinIO地址） */
    private String images;

    /** 是否公开到广场：0不公开 1公开 */
    private Integer isPublic;

    /** 话题标签（JSON数组，如 ["#每日晨读"]） */
    private String tags;
}
