package com.mcr.application.domain.body;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public class MultipartFileResource extends ByteArrayResource {
    private final String filename;

    public MultipartFileResource(MultipartFile file) throws IOException {
        super(file.getBytes());  // 转换为字节数组，避免 Jackson 解析 InputStream
        this.filename = file.getOriginalFilename();
    }

    @Override
    public String getFilename() {
        return this.filename;
    }
}