package com.epilogue.admin.common.foundation;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 公共实体基类，封装所有表通用的主键、创建时间、更新时间、逻辑删除字段。
 * <p>使用 MyBatis-Plus 自动填充（{@link com.baomidou.mybatisplus.core.handlers.MetaObjectHandler}）
 * 管理 createTime / updateTime，无需在业务代码中手动赋值。</p>
 *
 * @author epilogue
 */
@Getter
@Setter
public abstract class BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键 ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 删除标记：0 正常，2 已删除 */
    @TableLogic(value = "0", delval = "2")
    private String delFlag;

}
