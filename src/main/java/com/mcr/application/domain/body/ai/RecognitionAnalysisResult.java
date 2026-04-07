package com.mcr.application.domain.body.ai;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Data
public class RecognitionAnalysisResult {
    private RecognitionAnalysisBody body;
    private List<MultipartFile> files;
//    private MultipartFile previewFile;
}
