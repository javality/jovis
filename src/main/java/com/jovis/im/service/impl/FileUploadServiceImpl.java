package com.jovis.im.service.impl;

import com.jovis.im.common.ErrorCode;
import com.jovis.im.common.exception.BusinessException;
import com.jovis.im.config.CosConfig;
import com.jovis.im.service.FileUploadService;
import com.qcloud.cos.COSClient;
import com.qcloud.cos.model.ObjectMetadata;
import com.qcloud.cos.model.PutObjectResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

@Slf4j
@Service
public class FileUploadServiceImpl implements FileUploadService {

    @Autowired
    private COSClient cosClient;

    @Autowired
    private CosConfig cosConfig;

    @Override
    public String uploadFile(MultipartFile file, String directory) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "上传文件不能为空");
        }

        // 生成唯一文件名：directory + "/" + UUID + 原始文件扩展名
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String key = directory + "/" + UUID.randomUUID().toString().replace("-", "") + extension;

        try (InputStream inputStream = file.getInputStream()) {
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentLength(file.getSize());
            metadata.setContentType(file.getContentType());

            PutObjectResult result = cosClient.putObject(cosConfig.getBucket(), key, inputStream, metadata);
            log.info("文件上传成功, key={}, etag={}", key, result.getETag());
        } catch (IOException e) {
            log.error("文件上传失败, key={}", key, e);
            throw new BusinessException(ErrorCode.PARAM_ERROR, "文件上传失败");
        }

        // 返回完整的文件访问URL
        return cosConfig.getBaseUrl() + "/" + key;
    }
}