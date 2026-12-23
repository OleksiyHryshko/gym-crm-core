package org.example.client;

import org.example.client.dto.ActionType;
import org.example.client.dto.WorkloadRequest;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class WorkloadClientFallbackFactoryTest {

    @Test
    void create_ReturnsFallbackThatDoesNotThrow() {
        WorkloadClientFallbackFactory factory = new WorkloadClientFallbackFactory();
        WorkloadClient fallback = factory.create(new RuntimeException("Service down"));

        WorkloadRequest request = new WorkloadRequest(
                "John.Doe", "John", "Doe", true, LocalDate.now(), 60, ActionType.ADD);

        assertDoesNotThrow(() -> fallback.updateWorkload(request));
    }
}