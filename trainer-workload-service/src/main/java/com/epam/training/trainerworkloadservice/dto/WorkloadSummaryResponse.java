package com.epam.training.trainerworkloadservice.dto;

import java.util.List;

public record WorkloadSummaryResponse(
        String userName,
        String firstName,
        String lastName,
        boolean trainerStatus,
        List<YearSummary> years
) {

    public static record YearSummary(int year, List<MonthSummary> months) {}

    public static record MonthSummary(int month, int trainingSummaryDuration) {}
}
