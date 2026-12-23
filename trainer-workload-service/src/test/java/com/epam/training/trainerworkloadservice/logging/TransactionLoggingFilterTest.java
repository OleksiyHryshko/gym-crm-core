package com.epam.training.trainerworkloadservice.logging;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;

class TransactionLoggingFilterTest {

    private final TransactionLoggingFilter filter = new TransactionLoggingFilter();

    @Test
    void doFilter_WithIncomingTransactionId_ReusesSameIdAndClearsMdc() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/workload");
        request.addHeader("X-Transaction-Id", "tx-from-core-123");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertEquals("tx-from-core-123", response.getHeader("X-Transaction-Id"));
        assertNull(MDC.get(TransactionLoggingFilter.TRANSACTION_ID_KEY));
    }

    @Test
    void doFilter_WithoutTransactionId_GeneratesUuidAndClearsMdc() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/workload/John.Doe");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        String generated = response.getHeader("X-Transaction-Id");
        assertNotNull(generated);
        assertFalse(generated.isBlank());
        assertNull(MDC.get(TransactionLoggingFilter.TRANSACTION_ID_KEY));
    }
}