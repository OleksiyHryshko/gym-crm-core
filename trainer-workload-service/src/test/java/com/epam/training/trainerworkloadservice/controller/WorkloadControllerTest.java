package com.epam.training.trainerworkloadservice.controller;

import com.epam.training.trainerworkloadservice.dto.WorkloadRequest;
import com.epam.training.trainerworkloadservice.dto.WorkloadSummaryResponse;
import com.epam.training.trainerworkloadservice.dto.WorkloadSummaryResponse.MonthSummary;
import com.epam.training.trainerworkloadservice.dto.WorkloadSummaryResponse.YearSummary;
import com.epam.training.trainerworkloadservice.exception.GlobalExceptionHandler;
import com.epam.training.trainerworkloadservice.service.WorkloadService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.NoSuchElementException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class WorkloadControllerTest {

    private MockMvc mockMvc;

    @Mock
    private WorkloadService workloadService;

    @InjectMocks
    private WorkloadController workloadController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(workloadController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void updateWorkload_ValidRequest_Returns200Ok() throws Exception {
        String json = """
                {
                  "trainerUsername": "John.Doe",
                  "trainerFirstName": "John",
                  "trainerLastName": "Doe",
                  "isActive": true,
                  "trainingDate": "2026-11-29",
                  "trainingDuration": 60,
                  "actionType": "ADD"
                }
                """;

        mockMvc.perform(post("/api/workload")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());

        verify(workloadService).processWorkload(any(WorkloadRequest.class));
    }

    @Test
    void updateWorkload_InvalidRequest_Returns400BadRequest() throws Exception {
        String invalidJson = """
                {
                  "trainerUsername": "",
                  "trainerFirstName": "John",
                  "trainerLastName": "Doe",
                  "isActive": true,
                  "trainingDate": "2026-11-29",
                  "trainingDuration": -5,
                  "actionType": "ADD"
                }
                """;

        mockMvc.perform(post("/api/workload")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(workloadService);
    }

    @Test
    void getWorkload_ExistingTrainer_Returns200AndSummary() throws Exception {
        WorkloadSummaryResponse response = new WorkloadSummaryResponse(
                "John.Doe", "John", "Doe", true,
                List.of(new YearSummary(2026, List.of(new MonthSummary(11, 120))))
        );
        when(workloadService.getWorkloadSummary("John.Doe")).thenReturn(response);

        mockMvc.perform(get("/api/workload/John.Doe"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userName").value("John.Doe"))
                .andExpect(jsonPath("$.years[0].year").value(2026))
                .andExpect(jsonPath("$.years[0].months[0].month").value(11))
                .andExpect(jsonPath("$.years[0].months[0].trainingSummaryDuration").value(120));
    }

    @Test
    void getWorkload_NotFound_Returns404() throws Exception {
        when(workloadService.getWorkloadSummary("Unknown"))
                .thenThrow(new NoSuchElementException("Workload not found for trainer: Unknown"));

        mockMvc.perform(get("/api/workload/Unknown"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}