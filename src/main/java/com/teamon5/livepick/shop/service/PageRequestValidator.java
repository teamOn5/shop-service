package com.teamon5.livepick.shop.service;

// 목록 조회 시 페이지 번호와 크기 검증 (페이지는 0부터, 크기는 최대 100)
public final class PageRequestValidator {

    private static final int MAX_PAGE_SIZE = 100;

    private PageRequestValidator() {
    }

    public static void validate(int page, int size) {
        if (page < 0) {
            throw new IllegalArgumentException("페이지 번호는 0 이상이어야 합니다.");
        }

        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("페이지 크기는 1 이상 " + MAX_PAGE_SIZE + " 이하여야 합니다.");
        }
    }
}
