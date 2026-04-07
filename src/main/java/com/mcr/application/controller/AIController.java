package com.mcr.application.controller;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.mcr.application.domain.body.ai.RecognitionAnalysisBody;
import com.mcr.application.domain.body.ai.RecognitionAnalysisResponse;
import com.mcr.application.domain.body.ai.RecognitionAnalysisResult;
import com.mcr.application.service.AIService;
import com.mcr.application.service.RestService;
import com.mcr.common.R;
import com.mcr.framework.config.ControllerMessageConverterConfig;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Import;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@Import(ControllerMessageConverterConfig.class)
@JsonAutoDetect(getterVisibility = JsonAutoDetect.Visibility.NONE)
@RequestMapping("/ai")
public class AIController {
    @Resource
    private AIService aiServ;
    @Resource
    private RestService restService;

    @GetMapping("/success-callback")
    public R<String> aiSuccessCallback(@RequestParam Long recognitionId) {
        log.info("AI Fruit 任务完成，收到 RecognitionId: {}", recognitionId);
        RecognitionAnalysisResult result = aiServ.getRecognitionAnalysisResult(recognitionId);
        RecognitionAnalysisBody body = result.getBody();
        try {
            restService.aiReqRecognitionAnalysis(result.getBody(), result.getFiles());
            aiServ.clearInOutputFolder(recognitionId, body.getRecognitionTypeUid()); // remove result files.
            return R.success("AI 任务完成: " + recognitionId);
        } finally {
            aiServ.setAIStopAndContinueNext(null, body.getRecognitionTypeUid(), true);
        }
    }

    @GetMapping("/python-callback")
    public R<String> aiPythonCallback(@RequestParam Long recognitionId) {
        aiServ.pythonCallBackRec(recognitionId);
//        log.info("AI Python 任务完成，收到 RecognitionId: {}", recognitionId);
//        RecognitionAnalysisResult result = aiServ.getSuccessRecognitionAnalysisResult(recognitionId);
//        RecognitionAnalysisBody body = result.getBody();
//        try {
//            restService.aiReqRecognitionAnalysis(result.getBody(), result.getFiles());
//            aiServ.clearInOutputFolder(recognitionId, body.getRecognitionTypeUid()); // remove result files.
        return R.success("AI 任务完成: " + recognitionId);
//        } finally {
//            log.info("AI Python 任务完成，finally: {}", recognitionId);
////            aiServ.setAIStopAndContinueNext(null, body.getRecognitionTypeUid(), true);
//        }
    }

    /**
     * AI 识别请求
     */
    @PostMapping("/recognition-analysis")
    public R<RecognitionAnalysisResponse> startRecognitionAnalysis(@Validated @RequestBody RecognitionAnalysisBody body) {
        log.info("AIController.recognition - 收到 body：{}", body);
        return R.success(aiServ.recognitionAnalysis(body, false));
    }

}
