package com.mcr.application.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mcr.application.domain.body.CommonIDBody;
import com.mcr.application.domain.body.ai.*;
import com.mcr.common.AppConfig;
import com.mcr.common.R;
import com.mcr.common.constant.CacheNames;
import com.mcr.common.enums.ApiReqEnum;
import com.mcr.common.enums.type.RecognitionTypeEnum;
import com.mcr.common.exception.CommonException;
import com.mcr.framework.config.cache.RedisUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@Service
@EnableScheduling
public class AIService {
    @Resource
    private RestService restService;
    @Value("${masterServerIp}")
    private String masterServerIp;
    @Value("${FRUIT_INPUT}")
    private String inFruit;
    @Value("${FRUIT_OUTPUT}")
    private String outFruit;
    @Value("${BUD_INPUT}")
    private String inBud;
    @Value("${BUD_OUTPUT}")
    private String outBud;
    @Value("${environment}")
    private String environment;

    public void pythonCallBackRec(Long recognitionId) {
        log.info("AI Python 任务完成，收到 RecognitionId: {}", recognitionId);
        RecognitionAnalysisResult result = this.getSuccessRecognitionAnalysisResult(recognitionId);
        try {
            restService.aiReqRecognitionAnalysis(result.getBody(), result.getFiles());
        } finally {
            log.info("AI Python 任务完成，finally: {}", recognitionId);
        }
    }

    public Boolean prepareFile(RecognitionAnalysisBody body) {
        boolean isBud = body.getRecognitionTypeUid() == RecognitionTypeEnum.BUD;
        RecognitionAnalysisResponse result = new RecognitionAnalysisResponse();
        result.setProcessing(false);
        try {
            // 1. 确保目录存在
            // /home/ubuntu/XMUM_Detection_System/DurianFruit/Output
            Path folderInput = Paths.get(isBud ? inBud : inFruit);
            // 2. 清空 input 文件夹 《XMUM_Detection_System/xxx/Dataset》
            log.info("Clear input folder: {}", folderInput);
            DirectoryStream<Path> streamInput = Files.newDirectoryStream(folderInput);
            for (Path filePath : streamInput) {
                if (!Files.deleteIfExists(filePath))
                    log.warn("Failed to delete input file: {}", filePath);
            }
            Path folderOutput = Paths.get(isBud ? outBud : outFruit);
            log.info("Clear output folder: {}", folderOutput);
            DirectoryStream<Path> streamOutput = Files.newDirectoryStream(folderOutput);
            for (Path filePath : streamOutput) {
                if (!Files.deleteIfExists(filePath))
                    log.warn("Failed to delete output file: {}", filePath);
            }
            // 3. 处理每个文件
            int index = 1; // 从1开始编号
            for (RecognitionAnalysisData file : body.getRecognitionAnalysisData()) {
                String ip = environment.equals("dev") ? ":5003" : "";
                String fileUrl = "http://" + masterServerIp + ip + "/media/" + file.getFileUrl();
                String fileName = Paths.get(new URL(fileUrl).getPath()).getFileName().toString();
                String originalFileName = Paths.get(new URL(fileUrl).getPath()).getFileName().toString();
                // 拆分文件名和扩展名
                int dotIndex = originalFileName.lastIndexOf('.');
                String baseName = (dotIndex != -1) ? originalFileName.substring(0, dotIndex) : originalFileName;
                String extension = (dotIndex != -1) ? originalFileName.substring(dotIndex) : "";
                // 构建新的文件名，如：fruit_1.jpg
                String indexedFileName = baseName + "_" + index + extension;
                log.info("extension: {}", extension);
                Path targetPath = folderInput.resolve(indexedFileName);
                log.info("下载文件URL：{}", fileUrl);
                // 下载并保存文件
                try (InputStream in = new URL(fileUrl).openStream()) {
                    Files.copy(in, targetPath, StandardCopyOption.REPLACE_EXISTING);
                    log.info("文件 {} 下载成功，保存至：{}", fileName, targetPath);
                } catch (IOException e) {
                    log.error("下载文件 {} 失败: {}", fileUrl, e.getMessage());
                    return false;
                }
                index++;
            }
        } catch (IOException e) {
            log.error("文件保存失败：{}", e.getMessage(), e);
            return false;
        }
        return true;
    }

//    public Boolean processRunRecognition(RecognitionAnalysisBody body) {
//        if (!environment.equals("live"))
//            return processRunSimulateRecognition(body);
//        boolean isBud = body.getRecognitionTypeUid() == RecognitionTypeEnum.BUD;
//        String pythonProgram = isBud ? "run_ai_bud.sh" : "run_ai_durian.sh";
//        String scriptPath = isBud ? "/home/ubuntu/run_ai_bud.sh" : "/home/ubuntu/run_ai_fruit.sh";
//        String recognitionIdStr = body.getRecognitionId().toString();
//        try {
//            ProcessBuilder processBuilder = new ProcessBuilder(
//                    "bash",
//                    scriptPath,
//                    recognitionIdStr,                       // 第1参数：识别 ID
//                    String.valueOf(body.getGridColumns()),  // 第2参数：列数
//                    String.valueOf(body.getGridRows())      // 第3参数：行数
//            );
//            // 合并标准输出和错误输出，方便查看日志
//            processBuilder.redirectErrorStream(true);
//            Process process = processBuilder.start();
//            // 读取输出（合并后的）
//            try (BufferedReader reader = new BufferedReader(
//                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
//                String line;
//                while ((line = reader.readLine()) != null) {
//                    log.info("<OUTPUT> [{}] {}", pythonProgram, line);
//                }
//            }
//            // 等待进程结束，设置超时时间（例如2小时）
//            boolean finished = process.waitFor(15, TimeUnit.MINUTES);
//            if (!finished) {
//                // 超时处理
//                process.destroyForcibly();
//                log.error("Python脚本 [{}] 执行超时，已强制终止", pythonProgram);
//                return false;
//            }
//            int exitCode = process.exitValue();
//            log.info("Python脚本 [{}] 退出码: {}", pythonProgram, exitCode);
//            // 通常exitCode为0表示成功，非0表示有错误
//
//
//            return exitCode == 0;
//        } catch (IOException e) {
//            log.error("启动Python脚本 [{}] 失败: {}", pythonProgram, e.getMessage());
//            return false;
//        } catch (InterruptedException e) {
//            log.error("等待Python脚本 [{}] 执行时被中断: {}", pythonProgram, e.getMessage());
//            Thread.currentThread().interrupt(); // 恢复中断状态
//            return false;
//        }
//    }

//    public Boolean processRunSimulateRecognition(RecognitionAnalysisBody body) {
//        boolean isBud = body.getRecognitionTypeUid() == RecognitionTypeEnum.BUD;
//        Path folderInput = Paths.get(isBud ? inBud : inFruit);
//        try {
//            // ** 处理 dev 模拟 生产了 _output.json**
//            int index = 1;
//            for (RecognitionAnalysisData file : body.getRecognitionAnalysisData()) {
//                String originalFileName = Paths.get(new URL("http://" + masterServerIp + file.getFileUrl()).getPath()).getFileName().toString();
//                Path outputImagePath = convertFileToPathWithIndex(originalFileName, false, isBud, index);
//                Path outputJsonPath = convertFileToPathWithIndex(originalFileName, true, isBud, index);
//                // **模拟 JSON 数据**
//                AIOutputJson json = new AIOutputJson();
//                json.setImageName(outputImagePath.getFileName().toString());
//                json.setInstances(new ArrayList<>());
//                json.setNumberOfInstances(50);
//                try {
//                    // **写入 JSON 文件**
//                    ObjectMapper objectMapper = new ObjectMapper();
//                    String mockJson = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(json);
//                    Files.writeString(outputJsonPath, mockJson, StandardOpenOption.CREATE);
//                    log.info("模拟生成 {} 成功", outputJsonPath);
//                    // **模拟生成 _output 图片**
//                    String baseName = FilenameUtils.getBaseName(originalFileName);
//                    String extension = FilenameUtils.getExtension(originalFileName);
//                    Path originalImagePath = folderInput.resolve(baseName + "_" + index + "." + extension);
//                    if (Files.exists(originalImagePath)) {
//                        Files.copy(originalImagePath, outputImagePath, StandardCopyOption.REPLACE_EXISTING);
//                        log.info("模拟生成 _output 图片: {}", outputImagePath);
//                    }
//                } catch (IOException e) {
//                    log.error("创建模拟数据失败：{}", e.getMessage());
//                    throw new CommonException("创建模拟数据失败：" + e.getMessage());
//                }
//                index++;
//            }
//            this.pythonCallBackRec(body.getRecognitionId());
//            return true;
//        } catch (IOException e) {
//            log.error("", e.getMessage());
//            return false;
//        }
//    }


    public RecognitionAnalysisResult getSuccessRecognitionAnalysisResult(Long recognitionId) {
        // 1. 从Redis获取FRUIT和BUD的任务列表
        List<RecognitionAnalysisBody> fruitList = RedisUtils.getCacheList(CacheNames.AI_TASK_POOL + RecognitionTypeEnum.FRUIT);
        List<RecognitionAnalysisBody> budList = RedisUtils.getCacheList(CacheNames.AI_TASK_POOL + RecognitionTypeEnum.BUD);
        // 2. 合并两个列表并转换为Map
        Map<Long, RecognitionAnalysisBody> recognitionMap = Stream.concat(
                        fruitList.stream(),
                        budList.stream()
                )
                .collect(Collectors.toMap(
                        RecognitionAnalysisBody::getRecognitionId,
                        Function.identity(),
                        (existing, replacement) -> existing // 如果key冲突，保留已存在的值
                ));
        // 3. 从Map中获取指定的recognitionId对应的数据
        RecognitionAnalysisBody body = recognitionMap.get(recognitionId);
        if (body == null)
            throw new RuntimeException("未找到 recognitionId为" + recognitionId + "的任务数据");
        Boolean isBud = body.getRecognitionTypeUid() == RecognitionTypeEnum.BUD;
        log.info("Cache: {}", body);
        List<MultipartFile> files = new ArrayList<>();
        // Process output 目录下的文件
        try {
            int index = 1;
            for (RecognitionAnalysisData file : body.getRecognitionAnalysisData()) {
                String fileName = Paths.get(file.getFileUrl()).getFileName().toString();
                Path outputImagePath = convertFileToPathWithIndex(fileName, false, isBud, index);
                Path outputJsonPath = convertFileToPathWithIndex(fileName, true, isBud, index);
                // 设置输出文件
                if (Files.exists(outputImagePath)) {
                    file.setResultFileName(outputImagePath.getFileName().toString());
                    files.add(convertFileToMultipartFile(outputImagePath));
                    // file.setResultFile(convertFileToMultipartFile(outputImagePath));
                }
                if (Files.exists(outputJsonPath)) {
                    file.setResultJsonFileName(outputJsonPath.getFileName().toString());
                    files.add(convertFileToMultipartFile(outputJsonPath));  // Assuming this method exists
                    ObjectMapper objectMapper = new ObjectMapper();
                    AIOutputJson json = objectMapper.readValue(outputJsonPath.toFile(), AIOutputJson.class);
                    if (json != null && json.getNumberOfInstances() != null)
                        file.setQty(json.getNumberOfInstances());
                    // file.setResultJsonFile(convertFileToMultipartFile(outputJsonPath));
                }
                index++;
            }
            Path folderOutput = Paths.get(isBud ? outBud : outFruit);
            Path folderPreviewOriginalFile = folderOutput.resolve(recognitionId.toString() + "_ori_preview.jpg");
            Path folderPreviewResultFile = folderOutput.resolve(recognitionId.toString() + "_res_preview.jpg");

            MultipartFile previewOriginalFile;
            MultipartFile previewResultFile;
            if (Files.exists(folderPreviewOriginalFile)) {
                log.info("预览源文件：{}", folderPreviewOriginalFile);
                previewOriginalFile = convertFileToMultipartFile(folderPreviewOriginalFile);
                files.add(previewOriginalFile);
            }
            if (Files.exists(folderPreviewResultFile)) {
                log.info("预览输出文件：{}", folderPreviewResultFile);
                previewResultFile = convertFileToMultipartFile(folderPreviewResultFile);
                files.add(previewResultFile);
            }
            RecognitionAnalysisResult result = new RecognitionAnalysisResult();
            result.setBody(body);
            result.setFiles(files);
            return result;
        } catch (IOException e) {
            log.error("文件整合失败：{}", e.getMessage(), e);
            throw new CommonException("文件整合失败：" + e.getMessage());
        }
    }

    /* OLD */
    public void runRecognition(RecognitionAnalysisBody body) {
        boolean isBud = body.getRecognitionTypeUid() == RecognitionTypeEnum.BUD;
        String pythonProgram = isBud ? "run_ai_bud.sh" : "run_ai_durian.sh";
        String scriptPath = isBud ? "/home/ubuntu/run_ai_bud.sh" : "/home/ubuntu/run_ai_fruit.sh";
        String recognitionIdStr = body.getRecognitionId().toString();
        try {
            ProcessBuilder processBuilder = new ProcessBuilder("bash", scriptPath, recognitionIdStr);
            Process process = processBuilder.start();
            // 启动线程监控错误流
//            new Thread(() -> {
//                try (BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream(), StandardCharsets.UTF_8))) {
//                    String line;
//                    while ((line = errorReader.readLine()) != null) {
//                        if (line.contains("UserWarning") || line.toLowerCase().contains("warning")) {
//                            // 记录为 warning
//                            log.warn("<启动线程> line.contains('UserWarning') || line.toLowerCase().contains('warning')");
//                            // log.warn("Warning from {}: {}", pythonProgram, line);
//                        } else {
//                            // 记录为 error
//                            log.error("<启动线程> Error from {}: {}", pythonProgram, line);
//                            if (line.contains("some specific error condition")) {
//                                log.error("<启动线程> {} Error, setAIStopAndContinueNext", pythonProgram);
//                                this.setAIStopAndContinueNext(null, body.getRecognitionTypeUid(), true);
//                                break;
//                            }
//                        }
//                    }
//                } catch (IOException e) {
//                    log.error("Error reading error stream: {}", e.getMessage());
//                }
//            }).start();
            // 同时，你可以选择读取标准输出
            new Thread(() -> {
                try (BufferedReader outputReader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = outputReader.readLine()) != null) {
                        log.info("<标准输出> {} Log: {}", pythonProgram, line);
                    }
                } catch (IOException e) {
                    log.error("<标准输出> Error reading output stream: {}", e.getMessage());
                }
            }).start();
        } catch (IOException e) {
            log.error("Failed to run script {}: {}", scriptPath, e.getMessage());
        }
    }


    private void stopAndRunNextRecognition(RecognitionTypeEnum recognitionType) {
        Boolean isBud = recognitionType == RecognitionTypeEnum.BUD;
        List<RecognitionAnalysisBody> cacheList = RedisUtils.getCacheList(AppConfig.Redis_AI_Cache_Body + recognitionType);
        if (cacheList != null && !cacheList.isEmpty()) {
            RecognitionAnalysisBody firstItem = cacheList.get(0);
            try {
                CommonIDBody reqBody = new CommonIDBody();
                reqBody.setId(firstItem.getRecognitionId());
                restService.request(ApiReqEnum.REC_AI_ERROR, firstItem.getTnEmp(), reqBody);
                this.clearOutputFolder(isBud);
            } catch (Exception e) {
                log.error("ApiReqEnum.REC_AI_ERROR 请求失败：{}", e.getMessage());
            }
            this.setAIStopAndContinueNext(null, recognitionType, true);
        }
    }

    public void checkAIServiceStatus() {
        for (RecognitionTypeEnum recognitionType : RecognitionTypeEnum.values()) {
            AIServiceRunning isRun = RedisUtils.getCacheObject(AppConfig.Redis_AI_Recognition_RunFlag + recognitionType);
            if (isRun != null && isRun.getRun()) { // 如果服务正在运行
                Duration duration = Duration.between(isRun.getStartTime(), LocalDateTime.now()); // 计算时间差
                if (duration.toMinutes() >= 30) {  // 超过30分钟
                    log.info("AI Service {} is running for more than 30 minutes, stopping it now.", recognitionType);
                    this.stopAndRunNextRecognition(recognitionType);
                }
            } else { // 如果服务未运行
                List<RecognitionAnalysisBody> cacheList = RedisUtils.getCacheList(AppConfig.Redis_AI_Cache_Body + recognitionType);
                if (cacheList.size() > 0)
                    log.info("AI Service {} is not running, cacheList:{} starting it now.", recognitionType, cacheList.size());
                this.stopAndRunNextRecognition(recognitionType);
            }
        }
    }

    private boolean isRunning(RecognitionTypeEnum recognitionType) {
        AIServiceRunning isRun = RedisUtils.getCacheObject(AppConfig.Redis_AI_Recognition_RunFlag + recognitionType);
        return isRun != null && isRun.getRun();
    }

    private void setAIRun(RecognitionTypeEnum recognitionType) {
        RedisUtils.setCacheObject(AppConfig.Redis_AI_Recognition_RunFlag + recognitionType, new AIServiceRunning(true, LocalDateTime.now()));
    }

    private void setAIStop(RecognitionTypeEnum recognitionType) {
        RedisUtils.setCacheObject(AppConfig.Redis_AI_Recognition_RunFlag + recognitionType, new AIServiceRunning(false, LocalDateTime.now()));
    }

    private void insertCacheDataRecognition(RecognitionAnalysisBody body) {
        List<RecognitionAnalysisBody> cacheList = RedisUtils.getCacheList(AppConfig.Redis_AI_Cache_Body + body.getRecognitionTypeUid());
        if (cacheList == null) {
            cacheList = new ArrayList<>();
            cacheList.add(body);
        } else {
            cacheList.add(body);
        }
        RedisUtils.setCacheList(AppConfig.Redis_AI_Cache_Body + body.getRecognitionTypeUid(), cacheList);
    }

    private RecognitionAnalysisBody getCacheDataRecognition(Long recognitionId) {
        // 获取花蕾类型和果实类型的缓存列表
        List<RecognitionAnalysisBody> cacheBudList = RedisUtils.getCacheList(AppConfig.Redis_AI_Cache_Body + RecognitionTypeEnum.BUD);
        List<RecognitionAnalysisBody> cacheFruitList = RedisUtils.getCacheList(AppConfig.Redis_AI_Cache_Body + RecognitionTypeEnum.FRUIT);
        if (recognitionId == null)
            throw new CommonException("recognitionId.not.null");
        // 优先查找花蕾类型的缓存数据
        if (cacheBudList != null && !cacheBudList.isEmpty()) {
            RecognitionAnalysisBody result = cacheBudList.stream()
                    .filter(item -> recognitionId.equals(item.getRecognitionId()))
                    .findFirst()
                    .orElse(null);
            if (result != null)
                return result;
        }
        // 如果花蕾类型没有匹配，再查找果实类型的缓存数据
        if (cacheFruitList != null && !cacheFruitList.isEmpty()) {
            return cacheFruitList.stream()
                    .filter(item -> recognitionId.equals(item.getRecognitionId()))
                    .findFirst()
                    .orElse(null);
        }
        return null;
    }

    private void removeCacheDataRecognition(Long recognitionId, RecognitionTypeEnum recognitionType) {
        List<RecognitionAnalysisBody> cacheList = RedisUtils.getCacheList(AppConfig.Redis_AI_Cache_Body + recognitionType);
        if (cacheList != null && !cacheList.isEmpty()) {
            RecognitionAnalysisBody firstItem = cacheList.get(0); // 检查列表中第一个元素
            if (firstItem != null && firstItem.getRecognitionId().equals(recognitionId)) {
                cacheList.remove(0);  // 删除最早插入的元素
            } else { // 删除列表中所有与 recognitionId 匹配的元素
                cacheList.removeIf(item -> item.getRecognitionId().equals(recognitionId));
            }
            RedisUtils.setCacheList(AppConfig.Redis_AI_Cache_Body + recognitionType, cacheList); // 更新缓存
        }
    }

    private Path convertFileToPath(String originalFileName, Boolean isJson, Boolean isBud) {
        Path folderOutput = Paths.get(isBud ? outBud : outFruit);
        String baseName = FilenameUtils.getBaseName(originalFileName);
        String extension = FilenameUtils.getExtension(originalFileName);
        String outputImageName = baseName + "_output." + extension;
        String outputJsonName = baseName + ".json";
        return folderOutput.resolve(isJson ? outputJsonName : outputImageName);
    }

    private Path convertFileToPathWithIndex(String originalFileName, Boolean isJson, Boolean isBud, Integer index) {
        Path folderOutput = Paths.get(isBud ? outBud : outFruit);
        String baseName = FilenameUtils.getBaseName(originalFileName);
        String extension = FilenameUtils.getExtension(originalFileName);
        String outputImageName = baseName + "_output_" + index + "." + extension;
        String outputJsonName = baseName + "_" + index + ".json";
        return folderOutput.resolve(isJson ? outputJsonName : outputImageName);
    }

    public static MultipartFile convertFileToMultipartFile(Path filePath) throws IOException {
        String fileName = filePath.getFileName().toString();
        String contentType = Files.probeContentType(filePath);
        byte[] content = Files.readAllBytes(filePath);
        return new MockMultipartFile(
                fileName,
                fileName,
                contentType,
                content
        );
    }

    /**
     * Service Recognition
     */
    public RecognitionAnalysisResponse recognitionAnalysis(RecognitionAnalysisBody body, Boolean sourceFromCache) {
        Boolean isBud = body.getRecognitionTypeUid() == RecognitionTypeEnum.BUD;
        RecognitionAnalysisResponse result = new RecognitionAnalysisResponse();
        result.setProcessing(false);
        if (!sourceFromCache)
            this.insertCacheDataRecognition(body);
        // 判断是否AI正在被使用
        if (this.isRunning(body.getRecognitionTypeUid())) {
            log.info("AI 正在被使用, 先缓存数据：{}", body);
            return result;
        }
        // 1. 验证文件数组是否为空
        try {
            // 1. 确保目录存在
            Path folderInput = Paths.get(isBud ? inBud : inFruit);
            // 2. 处理每个文件
            for (RecognitionAnalysisData file : body.getRecognitionAnalysisData()) {
                String ip = environment.equals("dev") ? ":5003" : "";
                String fileUrl = "http://" + masterServerIp + ip + "/media/" + file.getFileUrl();
                String fileName = Paths.get(new URL(fileUrl).getPath()).getFileName().toString();
                Path targetPath = folderInput.resolve(fileName);
                log.info("下载文件URL：{}", fileUrl);
                // 下载并保存文件
                try (InputStream in = new URL(fileUrl).openStream()) {
                    Files.copy(in, targetPath, StandardCopyOption.REPLACE_EXISTING);
                    log.info("文件 {} 下载成功，保存至：{}", fileName, targetPath);
                } catch (IOException e) {
                    log.error("recognitionAnalysis 下载文件 {} 失败: {}", fileUrl, e.getMessage());
                    throw new CommonException("文件下载失败：" + e.getMessage());
                }
            }
            this.setAIRun(body.getRecognitionTypeUid());
            if (sourceFromCache) {
                try {
                    CommonIDBody reqBody = new CommonIDBody();
                    reqBody.setId(body.getRecognitionId());
                    restService.request(ApiReqEnum.REC_AI_START, body.getTnEmp(), reqBody);
                } catch (Exception e) {
                    log.error("ApiReqEnum.REC_AI_START 请求失败：{}", e.getMessage());
                }
            }
            String pythonProgram = isBud ? "run_ai_bud.sh" : "run_ai_durian.sh";
            if (environment.equals("live")) {
                log.info("运行：{} RecognitionId:{}", pythonProgram, body.getRecognitionId());
                this.runRecognition(body);
            } else {
                // ** 处理 dev 模拟 生产了 _output.json**
                for (RecognitionAnalysisData file : body.getRecognitionAnalysisData()) {
                    String originalFileName = Paths.get(new URL("http://" + masterServerIp + file.getFileUrl()).getPath()).getFileName().toString();
                    Path outputImagePath = convertFileToPath(originalFileName, false, isBud);
                    Path outputJsonPath = convertFileToPath(originalFileName, true, isBud);
                    // **模拟 JSON 数据**
                    AIOutputJson json = new AIOutputJson();
                    json.setImageName(outputImagePath.getFileName().toString());
                    json.setInstances(new ArrayList<>());
                    json.setNumberOfInstances(50);
                    try {
                        // **写入 JSON 文件**
                        ObjectMapper objectMapper = new ObjectMapper();
                        String mockJson = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(json);
                        Files.writeString(outputJsonPath, mockJson, StandardOpenOption.CREATE);
                        log.info("模拟生成 {} 成功", outputJsonPath);
                        // **模拟生成 _output 图片**
                        Path originalImagePath = folderInput.resolve(originalFileName);
                        if (Files.exists(originalImagePath)) {
                            Files.copy(originalImagePath, outputImagePath, StandardCopyOption.REPLACE_EXISTING);
                            log.info("模拟生成 _output 图片: {}", outputImagePath);
                        }
                    } catch (IOException e) {
                        log.error("创建模拟数据失败：{}", e.getMessage());
                        throw new CommonException("创建模拟数据失败：" + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            log.error("文件保存失败：{}", e.getMessage(), e);
            throw new CommonException("文件保存失败：" + e.getMessage());
        }
        result.setProcessing(true);
        return result;
    }


    public RecognitionAnalysisResult getRecognitionAnalysisResult(Long recognitionId) {
        List<MultipartFile> files = new ArrayList<>();
        RecognitionAnalysisBody body = this.getCacheDataRecognition(recognitionId);
        if (body == null)
            throw new CommonException("RecognitionAnalysisBody不存在");
        Boolean isBud = body.getRecognitionTypeUid() == RecognitionTypeEnum.BUD;
        log.info("Cache: {}", body);
        // Process output 目录下的文件
        try {
            for (RecognitionAnalysisData file : body.getRecognitionAnalysisData()) {
                String fileName = Paths.get(file.getFileUrl()).getFileName().toString();
                Path outputImagePath = convertFileToPath(fileName, false, isBud);
                Path outputJsonPath = convertFileToPath(fileName, true, isBud);
                // 设置输出文件
                if (Files.exists(outputImagePath)) {
                    file.setResultFileName(outputImagePath.getFileName().toString());
                    files.add(convertFileToMultipartFile(outputImagePath));
                    // file.setResultFile(convertFileToMultipartFile(outputImagePath));
                }
                if (Files.exists(outputJsonPath)) {
                    file.setResultJsonFileName(outputJsonPath.getFileName().toString());
                    files.add(convertFileToMultipartFile(outputJsonPath));  // Assuming this method exists
                    ObjectMapper objectMapper = new ObjectMapper();
                    AIOutputJson json = objectMapper.readValue(outputJsonPath.toFile(), AIOutputJson.class);
                    if (json != null && json.getNumberOfInstances() != null)
                        file.setQty(json.getNumberOfInstances());
                    // file.setResultJsonFile(convertFileToMultipartFile(outputJsonPath));
                }
            }
            RecognitionAnalysisResult result = new RecognitionAnalysisResult();
            result.setBody(body);
            result.setFiles(files);
            return result;
        } catch (IOException e) {
            log.error("文件整合失败：{}", e.getMessage(), e);
            throw new CommonException("文件整合失败：" + e.getMessage());
        }
    }

    private void clearOutputFolder(Boolean isBud) {
        Path folderOutput = Paths.get(isBud ? outBud : outFruit);
        try (Stream<Path> paths = Files.walk(folderOutput)) {
            // 遍历目录并删除所有文件
            paths.sorted(Comparator.reverseOrder()).map(Path::toFile) // 倒序删除，避免文件夹中的子文件夹阻碍删除
                    .forEach(file -> {
                        if (!file.isDirectory()) {
                            boolean deleted = file.delete(); // 删除文件
                            if (deleted) {
                                log.info("Deleted output file: " + file.getAbsolutePath());
                            } else {
                                log.error("Failed to delete output file: " + file.getAbsolutePath());
                            }
                        }
                    });
        } catch (IOException e) {
            log.error("Error while deleting files in output folder: {}", e.getMessage());
            e.printStackTrace();
        }
    }

    public void clearInOutputFolder(Long recognitionId, RecognitionTypeEnum recognitionType) {
        boolean isBud = recognitionType == RecognitionTypeEnum.BUD;
        Path folderInput = Paths.get(isBud ? inBud : inFruit);
        this.removeCacheDataRecognition(recognitionId, recognitionType);
        this.clearOutputFolder(isBud);
        // 删除输入目录中的所有文件
        try (Stream<Path> inputPaths = Files.walk(folderInput)) {
            inputPaths.sorted(Comparator.reverseOrder()).map(Path::toFile)
                    .forEach(file -> {
                        if (!file.isDirectory()) {
                            boolean deleted = file.delete();
                            if (deleted) {
                                log.info("Deleted input file: {}", file.getAbsolutePath());
                            } else {
                                log.error("Failed to delete input file: {}", file.getAbsolutePath());
                            }
                        }
                    });
        } catch (IOException e) {
            log.error("Error while deleting files in input folder: {}", e.getMessage());
            e.printStackTrace();
        }
    }

    public void setAIStopAndContinueNext(Long recognitionId, RecognitionTypeEnum recognitionType, Boolean continueNext) {
        this.setAIStop(recognitionType);
        if (continueNext) {
            List<RecognitionAnalysisBody> cacheList = RedisUtils.getCacheList(AppConfig.Redis_AI_Cache_Body + recognitionType);
            if (cacheList != null && !cacheList.isEmpty()) {
                log.info("{} CacheList:{}", recognitionType, cacheList.size());
                RecognitionAnalysisBody firstItem = cacheList.get(0); // 检查列表中第一个元素
                if (firstItem != null &&
                        (recognitionId == null || firstItem.getRecognitionId().equals(recognitionId))) {
                    log.info("{} ContinueNext, processing first cache data: {}", recognitionType, firstItem);
                    this.recognitionAnalysis(firstItem, true);
                    log.info("Recognition Analysis running...");
                }
            }
        }
    }
}


//    private void setAIStop(RecognitionTypeEnum recognitionType) {
//        RedisUtils.setCacheObject(AppConfig.Redis_AI_Recognition_RunFlag + recognitionType, new AIServiceRunning(false, LocalDateTime.now()));
//        List<RecognitionAnalysisBody> cacheList = RedisUtils.getCacheList(AppConfig.Redis_AI_Cache_Body + recognitionType);
//        if (cacheList != null && !cacheList.isEmpty()) {
//            RecognitionAnalysisBody firstItem = cacheList.get(0); // 检查列表中第一个元素
//            cacheList.remove(0);  // 删除最早插入的元素
//            if (RedisUtils.removeCacheItemByIndex(AppConfig.Redis_AI_Cache_Body + recognitionType, 0)) // 删除缓存
//                log.info("Remove {} RecognitionId:{}", firstItem.getRecognitionTypeUid(), firstItem.getRecognitionId());
//            else
//                log.error("Remove {} fail. RecognitionId:{}", firstItem.getRecognitionTypeUid(), firstItem.getRecognitionId());
//        }
//    }


//                if (isBud) {
//                    log.info("运行：run_ai_bud.sh. RecognitionId:{}", body.getRecognitionId());
//                    ProcessBuilder processBuilder = new ProcessBuilder("bash", "/home/ubuntu/run_ai_bud.sh", body.getRecognitionId().toString());
//                    processBuilder.start();
//                    RedisUtils.incrAtomicValue(AppConfig.Redis_AI_BUD_COUNT);
//                } else {
//                    log.info("运行：run_ai_durian.sh. RecognitionId:{}", body.getRecognitionId());
//                    ProcessBuilder processBuilder = new ProcessBuilder("bash", "/home/ubuntu/run_ai_durian.sh", body.getRecognitionId().toString());
//                    processBuilder.start();
//                    RedisUtils.incrAtomicValue(AppConfig.Redis_AI_FRUTI_COUNT);
//                }