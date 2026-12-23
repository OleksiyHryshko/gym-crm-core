package com.epam.training.trainerworkloadservice.controller;


import com.epam.training.trainerworkloadservice.dto.WorkloadRequest;
import com.epam.training.trainerworkloadservice.dto.WorkloadSummaryResponse;
import com.epam.training.trainerworkloadservice.service.WorkloadService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/workload")
public class WorkloadController {

    private final WorkloadService workloadService;

    @Autowired
    public WorkloadController(WorkloadService workloadService){
        this.workloadService = workloadService;
    }
    @PostMapping
    public ResponseEntity<Void> updateWorkload(@Valid @RequestBody WorkloadRequest request){
        workloadService.processWorkload(request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{username}")
    public ResponseEntity<WorkloadSummaryResponse> getWorkload(@PathVariable String username){
        return ResponseEntity.ok(workloadService.getWorkloadSummary(username));
    }
 }
