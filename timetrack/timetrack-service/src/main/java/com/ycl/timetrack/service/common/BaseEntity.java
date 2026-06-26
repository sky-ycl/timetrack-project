package com.ycl.timetrack.service.common;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Description: 实体公共基类（不含主键，主键由各 Entity 自行定义）
 * Author: ycl
 * Date: 2026-06-25
 */
@Data
public class BaseEntity implements Serializable {

    /** 逻辑删除：0未删除 1已删除 */
    @TableLogic
    private Integer deleted;

    /** 状态：0禁用 1启用 */
    private Integer state;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 创建人ID */
    @TableField(fill = FieldFill.INSERT)
    private Long createAccountId;

    /** 修改时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime modifyTime;

    /** 修改人ID */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Long modifyAccountId;
}
