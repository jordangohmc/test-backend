package com.mcr.application.service;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class AIServiceRunning {
    private Boolean run;
    private LocalDateTime startTime;

    public AIServiceRunning(Boolean run, LocalDateTime startTime) {
        this.run = run;
        this.startTime = startTime;
    }
}