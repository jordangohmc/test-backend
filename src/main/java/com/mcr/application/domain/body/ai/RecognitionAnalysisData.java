package com.mcr.application.domain.body.ai;

import lombok.Data;

@Data
public class RecognitionAnalysisData {
    private Long fileId;
    private String fileUrl;
    private Integer qty;
    private String resultFileName;
    private String resultJsonFileName;
    private Integer gridColumns;
    private Integer gridRows;
}
