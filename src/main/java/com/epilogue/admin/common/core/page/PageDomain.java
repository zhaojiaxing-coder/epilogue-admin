package com.epilogue.admin.common.core.page;

import lombok.Data;

/**
 * 分页请求参数，前端发送: { page: 1, size: 10 }
 *
 * @author epilogue
 */
@Data
public class PageDomain {

    /** 当前页码，默认第 1 页 */
    private Integer page = 1;

    /** 每页条数，默认 10 条 */
    private Integer size = 10;
}
