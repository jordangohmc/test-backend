package com.mcr.application.service;

import com.mcr.application.domain.dao.ai.AIProcessInfo;
import com.mcr.common.constant.CacheNames;
import com.mcr.common.enums.type.RecognitionTypeEnum;
import com.mcr.framework.config.cache.RedisUtils;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class AIProcess {
    private static final AIProcessInfo fruitCore = new AIProcessInfo();
    private static final AIProcessInfo bubCore = new AIProcessInfo();

    /**
     * 初始化单个处理核心
     */
    private void initCoreProcess(AIProcessInfo core, RecognitionTypeEnum type) {
        try {
            // 内存状态初始化
            core.setStartTime(LocalDateTime.now());
            core.setType(type);
            core.setRunning(false);
            core.setImages(0);
            core.setRecognitionId(0L);
            // Redis状态初始化（使用Hash结构存储）
            Map<String, AIProcessInfo> stateMap = new HashMap<>();
            stateMap.put(type.toString(), core);
            // 设置Redis缓存（过期时间24小时）
            RedisUtils.setCacheMap(CacheNames.AI_RUNNING + type, stateMap);
            log.info("Initialized {} process in Redis", type);
        } catch (Exception e) {
            log.error("Failed to initialize {} process: {}", type, e.getMessage());
            throw new RuntimeException("AI process initialization failed", e);
        }
    }

    public void begin() {
        // 1. 初始化水果识别任务
        initCoreProcess(fruitCore, RecognitionTypeEnum.FRUIT);
        // 2. 初始化花蕾识别任务
        initCoreProcess(bubCore, RecognitionTypeEnum.BUD);
        log.info("AI processing system initialized. FRUIT: {}, BUD: {}",
                fruitCore.getRunning(),
                bubCore.getRunning());
    }

    public boolean isRunning(RecognitionTypeEnum recType) {
        return recType == RecognitionTypeEnum.FRUIT ? fruitCore.getRunning() : bubCore.getRunning();
    }

    public void setRunning(RecognitionTypeEnum recType, Long recId, int images, Integer tnUid) {
        if (recType == RecognitionTypeEnum.FRUIT) {
            fruitCore.setRunning(true);
            fruitCore.setStartTime(LocalDateTime.now());
            fruitCore.setRecognitionId(recId);
            fruitCore.setImages(images);
            fruitCore.setTenantUid(tnUid);
            RedisUtils.setCacheMapValue(CacheNames.AI_RUNNING + recType, recType.toString(), fruitCore);
        }
    }

    public void setDone(RecognitionTypeEnum recType, Boolean success, Integer tnUid) {
        if (recType == RecognitionTypeEnum.FRUIT) {
            fruitCore.setRunning(false);
            fruitCore.setStartTime(LocalDateTime.now());
            if (success)
                fruitCore.setRecognitionId(0L);
            fruitCore.setError(!success);
            fruitCore.setImages(0);
            fruitCore.setTenantUid(tnUid);
            RedisUtils.setCacheMapValue(CacheNames.AI_RUNNING + recType, recType.toString(), fruitCore);
        }
    }

}
