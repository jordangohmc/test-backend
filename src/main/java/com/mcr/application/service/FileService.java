package com.mcr.application.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;

@Slf4j
@Service
public class FileService {
    @Value("${TEMP_MEDIA_PATH}")
    private String mediaTempPath;
    @Value("${MEDIA_PATH}")
    private String mediaPath;

    /**
     * 压缩视频文件 然后 存到指定位置
     *
     * @param tempFileName    [在缓存文件夹TempFolder ] 内的 - <文件ID>
     * @param saveFileNameAs  [命名文件名字 ] - <文件Name>
     * @param destinationPath [目标路径 ] - <mediaPath 基础上\...>
     */
    public void compressionVideo(String tempFileName, String saveFileNameAs, String destinationPath) throws Exception {
        String sourceFilePath = mediaTempPath + tempFileName;
        File sourceFile = new File(sourceFilePath);
        if (!sourceFile.exists())
            throw new Exception("Source file is missing.");

        String destinationPathFile = destinationPath != null ?
                mediaPath + destinationPath + "/" + saveFileNameAs + ".mp4"
                : mediaTempPath + "\\" + saveFileNameAs + ".mp4";
//                mediaPath + destinationPath + "/" + saveFileNameAs + "." + fileExtension
//                : mediaTempPath + "\\" + saveFileNameAs;
        log.info("Source: " + sourceFilePath);
        log.info("Target: " + destinationPathFile);
        File targetFile = new File(destinationPathFile);
        boolean success = false;
        String sStg = "";
        try {
            log.info("压缩总耗时：{} mSec", (System.currentTimeMillis()));
        } catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            if (targetFile.exists())
                if (!targetFile.delete())
                    log.warn("error");
            // if (!sourceFile.delete())
            //     log.warn("error");
        }
//        finally {
//            if (targetFile.exists() && sourceFile.exists()) {
//                if (!sourceFile.delete())
//                    log.warn("sourceFile.delete.error");
//            }
//        }
        if (targetFile.exists() && sourceFile.exists()) {
            if (!sourceFile.delete())
                log.warn("sourceFile.delete.error");
        }
    }
}