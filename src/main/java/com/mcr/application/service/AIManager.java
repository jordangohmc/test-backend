package com.mcr.application.service;

import com.mcr.application.domain.body.ai.RecognitionAnalysisBody;
import com.mcr.common.constant.CacheNames;
import com.mcr.common.enums.type.RecognitionTypeEnum;
import com.mcr.framework.config.cache.RedisUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;


@Slf4j
@Service
public class AIManager {
    @Resource
    private AIProcess aiProcess;
    @Resource
    private AIService aiServ;

    /**
     * 入口有定时器
     * redis
     * 和 python 完成后的API
     */
//    @Scheduled(fixedRate = 60 * 1000)  // 每0.5分钟执行一次
//    public void handleFruitNewTask() {
//        RecognitionTypeEnum typeFruit = RecognitionTypeEnum.FRUIT;
//        List<RecognitionAnalysisBody> cacheList = RedisUtils.getCacheList(CacheNames.AI_TASK_POOL + typeFruit);
//        if (!aiProcess.isRunning(typeFruit) && cacheList.size() > 0) {
//            log.info("FRUIT RecognitionAnalysisBody: {}", cacheList.get(0));
//            aiProcess.setRunning(
//                    typeFruit,
//                    cacheList.get(0).getRecognitionId(),
//                    cacheList.get(0).getRecognitionAnalysisData().size(),
//                    cacheList.get(0).getTnEmp().getTenantUid()
//            );
//            RecognitionAnalysisBody body = cacheList.get(0);
//            Boolean prepare = aiServ.prepareFile(cacheList.get(0));
//            if (prepare) {
//                Boolean success = aiServ.processRunRecognition(cacheList.get(0));
//                log.info("processRunRecognition Success: {}", success ? "成功" : "失败");
//                aiProcess.setDone(typeFruit, success, body.getTnEmp().getTenantUid());
//            } else {
//                log.error("prepareFile failed");
//                aiProcess.setDone(typeFruit, false, body.getTnEmp().getTenantUid());
//            }
//            RedisUtils.removeCacheItemByIndex(CacheNames.AI_TASK_POOL + typeFruit, 0);
//            if (cacheList.size() > 1) {
//                log.info("FRUIT next task, 还没处理: {}", cacheList.size());
//                handleFruitNewTask();
//            }
//        } else {
//            // isBusy
//            if (cacheList.size() > 0)
//                log.info("FRUIT isBusy current task have {}", cacheList.size());
//            else
//                log.info("FRUIT no Task");
//        }
//    }
}


//    public void handleFruitNewTask() {
//        RecognitionTypeEnum typeFruit = RecognitionTypeEnum.FRUIT;
//        List<RecognitionAnalysisBody> cacheList = RedisUtils.getCacheList(CacheNames.AI_TASK_POOL + typeFruit);
//        if (!aiProcess.isRunning(typeFruit) && cacheList.size() > 0) {
//            log.info("FRUIT RecognitionAnalysisBody: {}", cacheList.get(0));
//            aiProcess.setRunning(typeFruit, cacheList.get(0).getRecognitionId(), cacheList.get(0).getRecognitionAnalysisData().size());
//            if (aiService.prepareFile(cacheList.get(0))) {
//                Boolean success = aiService.processRunRecognition(cacheList.get(0));
//                log.info("processRunRecognition Success: {}", success ? "成功" : "失败");
//                if (success) {
//                    aiProcess.setDone(typeFruit);
//                    RedisUtils.removeCacheItemByIndex(CacheNames.AI_TASK_POOL + typeFruit, 0);
//                }
//            }
////            cacheList.forEach(item -> {
////                log.info("FRUIT RecognitionAnalysisBody: {}", item);
////                aiProcess.setRunning(typeFruit, item.getRecognitionId(), item.getRecognitionAnalysisData().size());
////                if (aiService.prepareFile(item))
////                    aiService.processRunRecognition(item);
////
////            });
////            aiProcess.setDone(typeFruit); must pun in python
//        } else {
//            // isBusy
//            if (cacheList.size() > 0)
//                log.info("FRUIT isBusy current task have {}", cacheList.size());
//            else
//                log.info("FRUIT no Task");
//        }
//    }