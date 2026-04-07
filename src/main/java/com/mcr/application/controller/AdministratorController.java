package com.mcr.application.controller;

import com.fasterxml.jackson.annotation.JsonAutoDetect;

import com.mcr.common.R;
import com.mcr.framework.config.ControllerMessageConverterConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Import;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;

@Slf4j
@RestController
@Import(ControllerMessageConverterConfig.class)
@JsonAutoDetect(getterVisibility = JsonAutoDetect.Visibility.NONE)
@RequestMapping("/administrator")
@Tag(name = "Administrator")
public class AdministratorController {
    private static final Path LOG_PATH = Paths.get("/home/ubuntu/application/log/ai-console.log");

    @GetMapping("/log")
    @Operation(summary = "Get log content incrementally")
    public R<String> getLog(@RequestParam(required = false, defaultValue = "0") long fromOffset) {
        try (RandomAccessFile raf = new RandomAccessFile(LOG_PATH.toFile(), "r")) {
            long fileLength = raf.length();
            if (fromOffset > fileLength) {
                fromOffset = fileLength; // 文件被截断了，跳到末尾
            }
            raf.seek(fromOffset);
            byte[] bytes = new byte[(int)(fileLength - fromOffset)];
            raf.readFully(bytes);
            String newContent = new String(bytes, StandardCharsets.UTF_8);
            return R.success(newContent);
        } catch (IOException e) {
            return R.error("Failed to read log file: " + e.getMessage());
        }
    }
}

