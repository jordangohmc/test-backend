package com.mcr.application.service;

import com.mcr.application.domain.body.MultipartFileResource;
import com.mcr.application.domain.body.ai.RecognitionAnalysisBody;
import com.mcr.common.BaseContext;
import com.mcr.common.R;
import com.mcr.common.entity.TenantEmployee;
import com.mcr.common.enums.ApiReqEnum;
import com.mcr.common.exception.CommonException;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
public class RestService {
    @Resource
    private RestTemplate restTemplate;
    @Value("${masterServerIp}")
    private String masterServerIp;
    @Value("${masterServerIpPort}")
    private String masterServerIpPort;

    public void aiReqRecognitionAnalysis(RecognitionAnalysisBody body, List<MultipartFile> files) {
        TenantEmployee tnEmp = body.getTnEmp();
        apiResponse(ApiReqEnum.REC_AI_DONE, body, null, RecognitionAnalysisBody.class, files, tnEmp.getDbName());
    }

    public void request(ApiReqEnum apiReqEnum, TenantEmployee tnEmp, Object requestBody) {
        apiResponse(apiReqEnum, requestBody, null, RecognitionAnalysisBody.class, tnEmp.getDbName());
    }

    private <T> HttpEntity<T> buildHttpEntityAndHeader(T requestBody, String tnDb) {
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.add("SERVER_TOKEN", "8888");
        if (tnDb != null)
            httpHeaders.add("Tenant-Database", tnDb);
        if (BaseContext.getCurrentId() != null) {
            httpHeaders.add("USER_ID", BaseContext.getCurrentId().toString());
        } else {
            httpHeaders.add("USER_ID", "8000");
        }
        if (requestBody != null) {
            return new HttpEntity<>(requestBody, httpHeaders);
        } else {
            return new HttpEntity<>(httpHeaders);
        }
    }

    private HttpEntity<?> buildHttpEntityAndHeader(Object requestBody, List<MultipartFile> files, String tnDb) {
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.add("SERVER_TOKEN", "8888");
        if (tnDb != null)
            httpHeaders.add("Tenant-Database", tnDb);
        // 如果有文件，创建 MultiValueMap 来存储文件和请求体
        if (files != null && !files.isEmpty()) {
            MultiValueMap<String, Object> map = new LinkedMultiValueMap<>();
            // 将 requestBody 添加到 map 中
            if (requestBody != null) {
                map.add("body", requestBody);  // 将 body 添加到表单项中
            }
            // 添加文件，转换为 ByteArrayResource
            try {
                for (MultipartFile file : files) {
                    map.add("files", new MultipartFileResource(file));
                }
            } catch (IOException ex) {
                log.error("Error processing file: {}", ex.getMessage());
                throw new CommonException("BO Server Disconnected. Please try later.");
            }
            // 设置 Content-Type 为 multipart/form-data
            httpHeaders.setContentType(MediaType.MULTIPART_FORM_DATA); // httpHeaders.setContentLength(file.length());
            // 返回带有文件和请求体的 HttpEntity
            return new HttpEntity<>(map, httpHeaders);
        }
        // 如果没有文件，则仅使用 requestBody 创建 HttpEntity
        if (requestBody != null) {
            return new HttpEntity<>(requestBody, httpHeaders);
        } else {
            return new HttpEntity<>(httpHeaders);  // 如果没有 requestBody，也没有文件
        }
    }

    public <T> T reqResponse(String apiUrl, HttpMethod method, HttpEntity<?> requestEntity) {
        try {
            // 确保 RestTemplate 支持 multipart/form-data
            ResponseEntity<R<T>> response = restTemplate.exchange(
                    apiUrl,
                    method,
                    requestEntity,
                    new ParameterizedTypeReference<>() {
                    }
            );
            // 检查响应状态
            if (response.getBody() == null || response.getBody().getCode() != HttpStatus.OK.value()) {
                throw new CommonException(response.getBody() != null ? response.getBody().getMessage() : "Empty response body");
            }
            log.info(Objects.requireNonNull(response.getBody()).getData().toString());
            return response.getBody().getData();
        } catch (RestClientException ex) {
            log.error(ex.toString());
            throw new CommonException("BO Server Disconnected Please try later.");
        }
    }

    public <T> T apiResponse(ApiReqEnum req, Object requestBody, String requestParam, Class<T> responseType, String tnDb) {
        String apiUrl = "http://" + masterServerIp + ":" + masterServerIpPort + req.getUrl();
        if (requestParam != null)
            apiUrl = apiUrl + "/" + requestParam;
        // 调用改进后的 buildHttpEntityAndHeader 方法
        HttpEntity<?> requestEntity = buildHttpEntityAndHeader(requestBody, tnDb);
        log.info("apiUrl: {}", apiUrl);
        log.info("requestData: {}", requestBody.toString());
        return this.reqResponse(apiUrl, req.getMethod(), requestEntity);
    }

    public <T> T apiResponse(ApiReqEnum req, Object requestBody, String requestParam, Class<T> responseType, List<MultipartFile> files, String tnDb) {
        String apiUrl = "http://" + masterServerIp + ":" + masterServerIpPort + req.getUrl();
        if (requestParam != null)
            apiUrl = apiUrl + "/" + requestParam;
        // 调用改进后的 buildHttpEntityAndHeader 方法
        HttpEntity<?> requestEntity = buildHttpEntityAndHeader(requestBody, files, tnDb);
        log.info("apiUrl: {}", apiUrl);
        log.info("requestData: {}", requestBody.toString());
        return this.reqResponse(apiUrl, req.getMethod(), requestEntity);
    }


}


/*
    public void aiReqRecognitionAnalysis(RecognitionAnalysisBody body, List<MultipartFile> files) {
        TenantEmployee tnEmp = body.getTnEmp();
        apiResponse(ApiReqEnum.REC_AI_DONE, body, null, RecognitionAnalysisBody.class, files, tnEmp.getDbName());
    }

    public void request(ApiReqEnum apiReqEnum, TenantEmployee tnEmp, Object requestBody) {
        apiResponse(apiReqEnum, requestBody, null, RecognitionAnalysisBody.class, tnEmp.getDbName());
    }

    private <T> HttpEntity<T> buildHttpEntityAndHeader(T requestBody, String tnDb) {
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.add("SERVER_TOKEN", "8888");
        if (tnDb != null)
            httpHeaders.add("Tenant-Database", tnDb);
        if (BaseContext.getCurrentId() != null) {
            httpHeaders.add("USER_ID", BaseContext.getCurrentId().toString());
        } else {
            httpHeaders.add("USER_ID", "8000");
        }
        if (requestBody != null) {
            return new HttpEntity<>(requestBody, httpHeaders);
        } else {
            return new HttpEntity<>(httpHeaders);
        }
    }

    private HttpEntity<?> buildHttpEntityAndHeader(Object requestBody, List<MultipartFile> files, String tnDb) {
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.add("SERVER_TOKEN", "8888");
        if (tnDb != null)
            httpHeaders.add("Tenant-Database", tnDb);
        // 如果有文件，创建 MultiValueMap 来存储文件和请求体
        if (files != null && !files.isEmpty()) {
            MultiValueMap<String, Object> map = new LinkedMultiValueMap<>();
            // 将 requestBody 添加到 map 中
            if (requestBody != null) {
                map.add("body", requestBody);  // 将 body 添加到表单项中
            }
            // 添加文件，转换为 ByteArrayResource
            try {
                for (MultipartFile file : files) {
                    map.add("files", new MultipartFileResource(file));
                }
            } catch (IOException ex) {
                log.error("Error processing file: {}", ex.getMessage());
                throw new CommonException("BO Server Disconnected. Please try later.");
            }
            // 设置 Content-Type 为 multipart/form-data
            httpHeaders.setContentType(MediaType.MULTIPART_FORM_DATA); // httpHeaders.setContentLength(file.length());
            // 返回带有文件和请求体的 HttpEntity
            return new HttpEntity<>(map, httpHeaders);
        }
        // 如果没有文件，则仅使用 requestBody 创建 HttpEntity
        if (requestBody != null) {
            return new HttpEntity<>(requestBody, httpHeaders);
        } else {
            return new HttpEntity<>(httpHeaders);  // 如果没有 requestBody，也没有文件
        }
    }

    @SuppressWarnings("unchecked")
    private HttpEntity<?> addPreviewFileToEntity(HttpEntity<?> originalEntity, MultipartFile previewFile) {
        if (previewFile == null || previewFile.isEmpty()) {
            return originalEntity; // 不处理，直接返回原始
        }
        // 获取原始 headers 和 body（必须是 MultiValueMap）
        HttpHeaders originalHeaders = originalEntity.getHeaders();
        Object originalBody = originalEntity.getBody();
        if (!(originalBody instanceof MultiValueMap))
            throw new IllegalStateException("Cannot add previewFile. Original body is not multipart/form-data.");
        MultiValueMap<String, Object> map = new LinkedMultiValueMap<>((MultiValueMap<String, Object>) originalBody);
        log.info("addPreviewFileToEntity originalHeaders: {}", originalHeaders);
        try {
            map.add("previewFile", new MultipartFileResource(previewFile));
        } catch (IOException e) {
            throw new RuntimeException("Failed to process previewFile", e);
        }
        return new HttpEntity<>(map, originalHeaders);
    }

    public <T> T reqResponse(String apiUrl, HttpMethod method, HttpEntity<?> requestEntity) {
        try {
            // 确保 RestTemplate 支持 multipart/form-data
            ResponseEntity<R<T>> response = restTemplate.exchange(
                    apiUrl,
                    method,
                    requestEntity,
                    new ParameterizedTypeReference<>() {
                    }
            );
            // 检查响应状态
            if (response.getBody() == null || response.getBody().getCode() != HttpStatus.OK.value()) {
                throw new CommonException(response.getBody() != null ? response.getBody().getMessage() : "Empty response body");
            }
            log.info(Objects.requireNonNull(response.getBody()).getData().toString());
            return response.getBody().getData();
        } catch (RestClientException ex) {
            log.error(ex.toString());
            throw new CommonException("BO Server Disconnected Please try later.");
        }
    }

    public <T> T apiResponse(ApiReqEnum req, Object requestBody, String requestParam, Class<T> responseType, String tnDb) {
        String apiUrl = "http://" + masterServerIp + ":" + masterServerIpPort + req.getUrl();
        if (requestParam != null)
            apiUrl = apiUrl + "/" + requestParam;
        // 调用改进后的 buildHttpEntityAndHeader 方法
        HttpEntity<?> requestEntity = buildHttpEntityAndHeader(requestBody, tnDb);
        log.info("apiUrl: {}", apiUrl);
        log.info("requestData: {}", requestBody.toString());
        return this.reqResponse(apiUrl, req.getMethod(), requestEntity);
    }

    public <T> T apiResponse(ApiReqEnum req, Object requestBody, String requestParam, Class<T> responseType, List<MultipartFile> files, String tnDb) {
        String apiUrl = "http://" + masterServerIp + ":" + masterServerIpPort + req.getUrl();
        if (requestParam != null)
            apiUrl = apiUrl + "/" + requestParam;
        // 调用改进后的 buildHttpEntityAndHeader 方法
        HttpEntity<?> requestEntity = buildHttpEntityAndHeader(requestBody, files, tnDb);
        log.info("apiUrl: {}", apiUrl);
        log.info("requestData: {}", requestBody.toString());
        return this.reqResponse(apiUrl, req.getMethod(), requestEntity);
    }

    public <T> T apiResponseAi(ApiReqEnum req, Object requestBody, String requestParam, Class<T> responseType, List<MultipartFile> files, MultipartFile previewFile, String tnDb) {
        String apiUrl = "http://" + masterServerIp + ":" + masterServerIpPort + req.getUrl();
        if (requestParam != null)
            apiUrl = apiUrl + "/" + requestParam;
        // 调用改进后的 buildHttpEntityAndHeader 方法
        HttpEntity<?> requestEntity = buildHttpEntityAndHeader(requestBody, files, tnDb);
        if (previewFile != null)
            requestEntity = addPreviewFileToEntity(requestEntity, previewFile);
        log.info("apiUrl: {}", apiUrl);
        log.info("requestData: {}", requestBody.toString());
        return this.reqResponse(apiUrl, req.getMethod(), requestEntity);
    }
* */