package com.business.backend.business;

import lombok.Getter;
import lombok.Setter;

/** 사업장 검색 조건 + 페이지 (쿼리 파라미터 바인딩) */
@Getter
@Setter
public class BusinessSearchCondition {
    private static final int DEFAULT_SIZE = 20;
    private static final int MAX_SIZE = 100;

    private String businessName;
    private String registrationNumber;
    private String detailedAddress;
    /** 폐기물 처리 방법 코드 (301001 소각 · 301002 매립 · 301003 재활용 · 301004 기타) */
    private String processMthCd;

    private int page = 1;
    private int size = DEFAULT_SIZE;

    /** 1 미만 페이지 · 범위를 벗어난 크기는 기본값으로 보정 */
    public int getPage() {
        return Math.max(page, 1);
    }

    public int getSize() {
        return (size < 1 || size > MAX_SIZE) ? DEFAULT_SIZE : size;
    }

    /** MyBatis 의 OFFSET 값 */
    public int getOffset() {
        return (getPage() - 1) * getSize();
    }
}
