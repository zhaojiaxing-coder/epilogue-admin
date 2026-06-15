package com.epilogue.admin.common.core.domain;

import com.epilogue.admin.common.enums.HttpStatus;

import java.util.HashMap;

/**
 * 统一响应结果封装，所有 Controller 方法均返回此对象。
 * 前端约定格式: { "code": 200, "msg": "success", "data": {...} }
 *
 * @author epilogue
 */
public class AjaxResult extends HashMap<String, Object> {

    private static final long serialVersionUID = 1L;

    /** 状态码 key */
    public static final String CODE_TAG = "code";

    /** 消息 key */
    public static final String MSG_TAG = "msg";

    /** 数据 key */
    public static final String DATA_TAG = "data";

    /**
     * 构造方法
     *
     * @param code 状态码
     * @param msg  消息
     * @param data 数据
     */
    public AjaxResult(int code, String msg, Object data) {
        super.put(CODE_TAG, code);
        super.put(MSG_TAG, msg);
        if (data != null) {
            super.put(DATA_TAG, data);
        }
    }

    /** 操作成功（无数据） */
    public static AjaxResult success() {
        return new AjaxResult(HttpStatus.SUCCESS, "success", null);
    }

    /** 操作成功（带数据） */
    public static AjaxResult success(Object data) {
        return new AjaxResult(HttpStatus.SUCCESS, "success", data);
    }

    /** 操作成功（自定义消息 + 数据） */
    public static AjaxResult success(String msg, Object data) {
        return new AjaxResult(HttpStatus.SUCCESS, msg, data);
    }

    /** 操作失败（默认消息） */
    public static AjaxResult error() {
        return new AjaxResult(HttpStatus.ERROR, "error", null);
    }

    /** 操作失败（自定义消息） */
    public static AjaxResult error(String msg) {
        return new AjaxResult(HttpStatus.ERROR, msg, null);
    }

    /** 操作失败（自定义状态码 + 消息） */
    public static AjaxResult error(int code, String msg) {
        return new AjaxResult(code, msg, null);
    }
}
