package com.mcr.framework.config;

import com.mcr.application.service.AIProcess;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

@Configuration
public class AIConfig {
    @Bean
    @Scope("singleton")
    public AIProcess aiProcess() {
        AIProcess process = new AIProcess();
        process.begin();  // 手动初始化
        return process;
    }
}
