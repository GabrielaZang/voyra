package com.voyra.common.page;

import java.util.List;

public record PageResult<T>(
        List<T> records,
        long totalCount,
        int pageNum,
        int pageSize,
        int totalPages
) {

    public PageResult {
        records = records == null ? List.of() : List.copyOf(records);
        totalPages = calculateTotalPages(totalCount, pageSize);
    }

    public static <T> PageResult<T> of(List<T> records, long totalCount, PageQuery query) {
        return new PageResult<>(
                records,
                totalCount,
                query.pageNum(),
                query.pageSize(),
                calculateTotalPages(totalCount, query.pageSize()));
    }

    public static <T> PageResult<T> empty(PageQuery query) {
        return new PageResult<>(List.of(), 0L, query.pageNum(), query.pageSize(), 0);
    }

    private static int calculateTotalPages(long totalCount, int pageSize) {
        if (totalCount <= 0 || pageSize <= 0) {
            return 0;
        }
        long totalPages = totalCount / pageSize;
        if (totalCount % pageSize != 0) {
            totalPages++;
        }
        return (int) totalPages;
    }
}
