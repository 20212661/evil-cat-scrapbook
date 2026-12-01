package com.evilcat.scrapbook.common;

/** 批量调整排序时的一行：{ id, sortOrder }。 */
public record SortItem(Long id, Integer sortOrder) {
}
