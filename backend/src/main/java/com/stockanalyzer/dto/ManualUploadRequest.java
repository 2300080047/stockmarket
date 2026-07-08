package com.stockanalyzer.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public class ManualUploadRequest {

    @NotEmpty(message = "At least one tick is required")
    @Valid
    private List<ManualTickRequest> ticks;

    public List<ManualTickRequest> getTicks() {
        return ticks;
    }

    public void setTicks(List<ManualTickRequest> ticks) {
        this.ticks = ticks;
    }
}
