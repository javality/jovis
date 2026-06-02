package com.jovis.im.controller;

import com.jovis.im.common.ErrorCode;
import com.jovis.im.common.Result;
import com.jovis.im.common.exception.BusinessException;
import com.jovis.im.service.FileUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/file")
public class FileUploadController {

    @Autowired
    private FileUploadService fileUploadService;

    private static final List<String> ALLOWED_IMAGE_TYPES = Arrays.asList("jpg", "jpeg", "png", "gif", "webp");
    private static final long MAX_IMAGE_SIZE = 10 * 1024 * 1024; // 10MB

    private static final List<String> ALLOWED_AUDIO_TYPES = Arrays.asList("mp3", "wav", "aac", "m4a", "amr", "webm", "ogg");
    private static final long MAX_AUDIO_SIZE = 20 * 1024 * 1024; // 20MB

    /**
     * 上传图片
     */
    @PostMapping("/upload/image")
    public Result<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
        // 校验文件类型
        String extension = getFileExtension(file.getOriginalFilename());
        if (extension == null || !ALLOWED_IMAGE_TYPES.contains(extension.toLowerCase())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "不支持的图片类型，仅支持 jpg, jpeg, png, gif, webp");
        }
        // 校验文件大小
        if (file.getSize() > MAX_IMAGE_SIZE) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "图片文件大小不能超过10MB");
        }

        String url = fileUploadService.uploadFile(file, "image");
        Map<String, String> result = new HashMap<>();
        result.put("url", url);
        result.put("fileName", file.getOriginalFilename());
        result.put("fileSize", String.valueOf(file.getSize()));
        return Result.ok(result);
    }

    /**
     * 上传音频
     */
    @PostMapping("/upload/audio")
    public Result<Map<String, String>> uploadAudio(@RequestParam("file") MultipartFile file) {
        // 校验文件类型
        String extension = getFileExtension(file.getOriginalFilename());
        if (extension == null || !ALLOWED_AUDIO_TYPES.contains(extension.toLowerCase())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "不支持的音频类型，仅支持 mp3, wav, aac, m4a, amr");
        }
        // 校验文件大小
        if (file.getSize() > MAX_AUDIO_SIZE) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "音频文件大小不能超过20MB");
        }

        String url = fileUploadService.uploadFile(file, "audio");
        Map<String, String> result = new HashMap<>();
        result.put("url", url);
        result.put("fileName", file.getOriginalFilename());
        result.put("fileSize", String.valueOf(file.getSize()));
        return Result.ok(result);
    }

    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return null;
        }
        return filename.substring(filename.lastIndexOf(".") + 1);
    }
}