package com.mcr.application.domain.body.ai;

import com.mcr.common.entity.TenantEmployee;
import com.mcr.common.enums.type.RecognitionTypeEnum;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class RecognitionAnalysisBody {
    private Long recognitionId;
    private RecognitionTypeEnum recognitionTypeUid; // 1:Flower Bud, 2:Fruits
    private List<RecognitionAnalysisData> recognitionAnalysisData;
    private Integer gridColumns;
    private Integer gridRows;
    private TenantEmployee tnEmp;
}

