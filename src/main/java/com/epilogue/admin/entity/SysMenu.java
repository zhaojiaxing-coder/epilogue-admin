package com.epilogue.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 系统菜单实体 */
@Data
@TableName("sys_menu")
public class SysMenu {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long parentId;
    private String title;
    private String path;
    private String component;
    private String icon;
    private Integer sort;
    private Boolean hidden;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
