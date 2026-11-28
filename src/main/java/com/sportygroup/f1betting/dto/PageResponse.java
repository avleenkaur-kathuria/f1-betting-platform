package com.sportygroup.f1betting.dto;

import java.util.List;

/**
 * A page of results with the paging values and total number of matching items.
 *
 * @param <T> item type
 * @param content items in this page
 * @param page zero-based page number
 * @param size requested page size
 * @param totalElements number of matching items across all pages
 * @param totalPages number of pages required for all matching items
 */
public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

    /**
     * Builds a page response and calculates the number of pages.
     *
     * @param content items in this page
     * @param page zero-based page number
     * @param size maximum number of items per page
     * @param totalElements total matching item count across all pages
     * @param <T> item type
     * @return the page response
     */
    public static <T> PageResponse<T> of(List<T> content, int page, int size, long totalElements) {
        int totalPages = (int) ((totalElements + size - 1) / size);
        return new PageResponse<>(content, page, size, totalElements, totalPages);
    }
}
