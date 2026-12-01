package com.evilcat.scrapbook.controller.admin;

import java.io.IOException;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.evilcat.scrapbook.common.Result;
import com.evilcat.scrapbook.service.StorageService;
import com.evilcat.scrapbook.service.StorageService.StoredFile;

@RestController
@RequestMapping("/api/admin")
public class AdminUploadController {

    private final StorageService storageService;

    public AdminUploadController(StorageService storageService) {
        this.storageService = storageService;
    }

    /** 表单字段名固定为 file，返回可直接使用的 url。 */
    @PostMapping("/upload")
    public Result<StoredFile> upload(@RequestParam("file") MultipartFile file) throws IOException {
        return Result.ok(storageService.store(file));
    }
}
