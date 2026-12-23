package org.example.client;

import feign.RequestTemplate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.junit.jupiter.api.Assertions.*;

class FeignAuthAndTxInterceptorTest {

    private final FeignAuthAndTxInterceptor interceptor = new FeignAuthAndTxInterceptor();

    @AfterEach
    void cleanup() {
        MDC.clear();
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void apply_ForwardsAuthorizationAndTransactionIdHeaders() {
        MDC.put("transactionId", "tx-999");
        MockHttpServletRequest servletRequest = new MockHttpServletRequest();
        servletRequest.addHeader(HttpHeaders.AUTHORIZATION, "Bearer jwt-abc");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(servletRequest));

        RequestTemplate template = new RequestTemplate();
        interceptor.apply(template);

        assertTrue(template.headers().get("X-Transaction-Id").contains("tx-999"));
        assertTrue(template.headers().get(HttpHeaders.AUTHORIZATION).contains("Bearer jwt-abc"));
    }

    @Test
    void apply_WithoutContext_LeavesHeadersEmpty() {
        RequestTemplate template = new RequestTemplate();
        interceptor.apply(template);

        assertFalse(template.headers().containsKey("X-Transaction-Id"));
        assertFalse(template.headers().containsKey(HttpHeaders.AUTHORIZATION));
    }
}