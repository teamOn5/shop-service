package com.teamon5.livepick.shop.exception;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.ErrorCodeValidator;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class ShopErrorCodeTest {

    @Test
    void 에러_코드_규칙을_지킨다() {
        assertThatCode(() -> ErrorCodeValidator.validate(ShopErrorCode.values())).doesNotThrowAnyException();
    }

    @Test
    void 상세_내용이_없으면_에러_코드_메시지를_사용한다() {
        BusinessException exception = new BusinessException(ShopErrorCode.SHOP_NOT_FOUND);

        assertThat(exception.getMessage()).isEqualTo("존재하지 않는 쇼핑몰입니다.");
        assertThat(exception.getErrorCode().status().value()).isEqualTo(404);
    }
}
