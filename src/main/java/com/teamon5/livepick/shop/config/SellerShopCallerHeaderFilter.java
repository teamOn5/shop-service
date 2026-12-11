package com.teamon5.livepick.shop.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.regex.Pattern;

// [추가 2026-12-11] 서비스 간 호출 호환
// product-service는 쇼핑몰 오너를 확인할 때 GET /api/v1/seller/shop/{shopUuid} 를 부르면서
// X-Account-Id 대신 X-User-UUID(같은 계정 UUID)만 보냄 → 공통 인증에서 401이 나 상품 기능이 모두 실패함
// 이 조회 하나에 한해, 공통 인증보다 먼저 X-User-UUID 값을 X-Account-Id로 옮겨 줌
// product-service가 X-Account-Id를 보내게 되면 이 필터는 지우면 됨
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class SellerShopCallerHeaderFilter extends OncePerRequestFilter {

    private static final String ACCOUNT_ID_HEADER = "X-Account-Id";
    private static final String USER_UUID_HEADER = "X-User-UUID";
    private static final Pattern SELLER_SHOP_PATH = Pattern.compile("^/api/v1/seller/shop/[^/]+$");

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());

        return !"GET".equals(request.getMethod())
                || !SELLER_SHOP_PATH.matcher(path).matches()
                || request.getHeader(ACCOUNT_ID_HEADER) != null
                || request.getHeader(USER_UUID_HEADER) == null;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        filterChain.doFilter(new AccountIdRequest(request, request.getHeader(USER_UUID_HEADER)), response);
    }

    private static final class AccountIdRequest extends HttpServletRequestWrapper {

        private final String accountId;

        private AccountIdRequest(HttpServletRequest request, String accountId) {
            super(request);
            this.accountId = accountId;
        }

        @Override
        public String getHeader(String name) {
            return ACCOUNT_ID_HEADER.equalsIgnoreCase(name) ? accountId : super.getHeader(name);
        }

        @Override
        public Enumeration<String> getHeaders(String name) {
            return ACCOUNT_ID_HEADER.equalsIgnoreCase(name)
                    ? Collections.enumeration(List.of(accountId))
                    : super.getHeaders(name);
        }

        @Override
        public Enumeration<String> getHeaderNames() {
            List<String> names = new ArrayList<>(Collections.list(super.getHeaderNames()));
            names.add(ACCOUNT_ID_HEADER);

            return Collections.enumeration(names);
        }
    }
}
