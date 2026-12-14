package com.teamon5.livepick.shop.service;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.shop.exception.ShopErrorCode;

// 목록 조회 시 페이지 번호와 크기 검증 (페이지는 0부터, 크기는 최대 100)
public final class PageRequestValidator {

    private static final int MAX_PAGE_SIZE = 100;

    private PageRequestValidator() {
    }

    public static void validate(int page, int size) {
        if (page < 0) {
            throw new BusinessException(ShopErrorCode.INVALID_PAGE_NUMBER);
        }

        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new BusinessException(ShopErrorCode.INVALID_PAGE_SIZE);
        }
    }
}
