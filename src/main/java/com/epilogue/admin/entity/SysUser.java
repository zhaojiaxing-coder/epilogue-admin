package com.epilogue.admin.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统用户实体，映射 sys_user 表
 *
 * @author epilogue
 */
@Data
@TableName("sys_user")
public class SysUser {

    /** 用户 ID，主键自增 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户名 */
    private String username;

    /** 密码（MD5 加密） */
    private String password;

    /** 昵称 */
    private String nickname;

    /** 邮箱 */
    private String email;

    /** 手机号 */
    private String phone;

    /** 头像 URL */
    private String avatar;

    /** 状态：0=正常，1=停用 */
    private String status;

    /** 角色 */
    private String role;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 删除标记：0=正常，2=已删除（逻辑删除） */
    @TableLogic(value = "0", delval = "2")
    private String delFlag;
}
