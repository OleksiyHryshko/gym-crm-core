package org.example.client;

import org.example.client.dto.WorkloadRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "trainer-workload-service",
        fallbackFactory = WorkloadClientFallbackFactory.class
)
public interface WorkloadClient {

    @PostMapping("/api/workload")
    void updateWorkload(@RequestBody WorkloadRequest request);
}