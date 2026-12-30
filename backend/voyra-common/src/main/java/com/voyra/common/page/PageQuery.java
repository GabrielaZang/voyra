package com.voyra.common.page;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record PageQuery(
        @Min(1) Integer pageNum,
        @Min(1) @Max(100) Integer pageSize
) {

    public static final int DEFAULT_PAGE_NUM = 1;
    public static final int DEFAULT_PAGE_SIZE = 10;

    public PageQuery {
        pageNum = pageNum == null ? DEFAULT_PAGE_NUM : pageNum;
        pageSize = pageSize == null ? DEFAULT_PAGE_SIZE : pageSize;
    }

    public PageQuery() {
        this(DEFAULT_PAGE_NUM, DEFAULT_PAGE_SIZE);
    }
}
