package com.business.backend.common;

import java.util.List;

/**
 * 페이지 단위 목록 응답
 *
 * @param items 현재 페이지 항목
 * @param total 조건에 맞는 전체 건수
 * @param page  현재 페이지 (1부터)
 * @param size  페이지 크기
 */
public record PageResponse<T>(List<T> items, int total, int page, int size) {
}
