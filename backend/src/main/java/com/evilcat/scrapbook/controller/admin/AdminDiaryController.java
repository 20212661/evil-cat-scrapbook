package com.evilcat.scrapbook.controller.admin;

import java.time.LocalDateTime;

import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.evilcat.scrapbook.common.BusinessException;
import com.evilcat.scrapbook.common.PageResult;
import com.evilcat.scrapbook.common.Result;
import com.evilcat.scrapbook.entity.DiaryEntry;
import com.evilcat.scrapbook.service.DiaryService;
import com.evilcat.scrapbook.service.StorageService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/diary")
public class AdminDiaryController {

    /** 手账编辑器保存布局：layoutJson 必填，preview 是导出的预览图 data URL（可空）。 */
    public record LayoutSaveRequest(String layoutJson, String preview) {
    }

    private final DiaryService diaryService;
    private final StorageService storageService;

    public AdminDiaryController(DiaryService diaryService, StorageService storageService) {
        this.diaryService = diaryService;
        this.storageService = storageService;
    }

    @GetMapping
    public Result<PageResult<DiaryEntry>> page(@RequestParam(defaultValue = "1") long page,
                                               @RequestParam(defaultValue = "10") long size,
                                               @RequestParam(required = false) String keyword,
                                               @RequestParam(required = false) Boolean published) {
        return Result.ok(diaryService.pageAdmin(page, size, keyword, published));
    }

    @GetMapping("/{id}")
    public Result<DiaryEntry> get(@PathVariable long id) {
        return Result.ok(diaryService.getOrThrow(id));
    }

    @PostMapping
    public Result<DiaryEntry> create(@Valid @RequestBody DiaryEntry in) {
        in.setId(null);
        normalize(in);
        LocalDateTime now = LocalDateTime.now();
        in.setCreatedAt(now);
        in.setUpdatedAt(now);
        if (in.getLikes() == null) {
            in.setLikes(0);
        }
        diaryService.save(in);
        return Result.ok(in);
    }

    @PutMapping("/{id}")
    public Result<DiaryEntry> update(@PathVariable long id, @Valid @RequestBody DiaryEntry in) {
        DiaryEntry e = diaryService.getOrThrow(id);
        e.setDiaryDate(in.getDiaryDate());
        e.setTitle(in.getTitle());
        e.setContent(in.getContent());
        e.setMood(in.getMood());
        e.setWeather(in.getWeather());
        e.setMediaType(in.getMediaType());
        e.setMediaUrl(in.getMediaUrl());
        e.setPreviewUrl(in.getPreviewUrl());
        e.setLayoutJson(in.getLayoutJson());
        e.setPublished(in.getPublished());
        normalize(e);
        e.setUpdatedAt(LocalDateTime.now());
        diaryService.updateById(e);
        return Result.ok(e);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable long id) {
        diaryService.removeById(id);
        return Result.ok();
    }

    @PutMapping("/{id}/layout")
    public Result<DiaryEntry> saveLayout(@PathVariable long id, @RequestBody LayoutSaveRequest req) {
        if (req == null || !StringUtils.hasText(req.layoutJson())) {
            throw new BusinessException("布局数据是空的");
        }
        DiaryEntry e = diaryService.getOrThrow(id);
        e.setLayoutJson(req.layoutJson());
        if (StringUtils.hasText(req.preview())) {
            e.setPreviewUrl(storageService.storeDataUrl(req.preview()).url());
        }
        e.setUpdatedAt(LocalDateTime.now());
        diaryService.updateById(e);
        return Result.ok(e);
    }

    @PatchMapping("/{id}/publish")
    public Result<DiaryEntry> publish(@PathVariable long id, @RequestParam(defaultValue = "true") boolean value) {
        DiaryEntry e = diaryService.getOrThrow(id);
        e.setPublished(value);
        e.setUpdatedAt(LocalDateTime.now());
        diaryService.updateById(e);
        return Result.ok(e);
    }

    private static void normalize(DiaryEntry e) {
        if (!StringUtils.hasText(e.getMediaType())) {
            e.setMediaType("none");
        }
        if (!StringUtils.hasText(e.getMediaUrl())) {
            e.setMediaUrl(null);
            if ("image".equals(e.getMediaType()) || "video".equals(e.getMediaType())) {
                e.setMediaType("none");
            }
        }
        if (e.getPublished() == null) {
            e.setPublished(false);
        }
    }
}
