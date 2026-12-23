package org.example.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
public class WorkloadClientFallbackFactory implements FallbackFactory<WorkloadClient> {

    private static final Logger log = LoggerFactory.getLogger(WorkloadClientFallbackFactory.class);

    @Override
    public WorkloadClient create(Throwable cause) {
        return request -> log.error(
                "Circuit Breaker fallback: failed to send {} workload for trainer '{}'. Reason: {}",
                request.actionType(), request.trainerUsername(), cause.getMessage()
        );
    }
}