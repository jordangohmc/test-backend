package com.mcr.application.domain.dao.ai;

import com.mcr.common.enums.type.RecognitionTypeEnum;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class AIProcessInfo implements Serializable {
    private Long recognitionId = 0L;
    private Boolean running = false;
    private Boolean error = false;
    private Integer images = 0;
    private RecognitionTypeEnum type;
    private LocalDateTime startTime;
    private Integer tenantUid;
}
