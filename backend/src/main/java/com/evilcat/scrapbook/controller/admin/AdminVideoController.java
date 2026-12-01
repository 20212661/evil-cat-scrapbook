package com.evilcat.scrapbook.controller.admin;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.evilcat.scrapbook.common.Result;
import com.evilcat.scrapbook.common.SortItem;
import com.evilcat.scrapbook.entity.CatVideo;
import com.evilcat.scrapbook.service.VideoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/videos")
public class AdminVideoController {

    private final VideoService videoService;

    public AdminVideoController(VideoService videoService) {
        this.videoService = videoService;
    }

    @GetMapping
    public Result<List<CatVideo>> list() {
        return Result.ok(videoService.listAll());
    }

    @PostMapping
    public Result<CatVideo> create(@Valid @RequestBody CatVideo in) {
        in.setId(null);
        videoService.normalizeSource(in);
        in.setLikes(0);
        if (in.getPublished() == null) {
            in.setPublished(true);
        }
        if (in.getSortOrder() == null) {
            in.setSortOrder((int) videoService.count());
        }
        in.setCreatedAt(LocalDateTime.now());
        videoService.save(in);
        return Result.ok(in);
    }

    @PutMapping("/{id}")
    public Result<CatVideo> update(@PathVariable long id, @Valid @RequestBody CatVideo in) {
        CatVideo v = videoService.getOrThrow(id);
        videoService.normalizeSource(in);
        v.setTitle(in.getTitle());
        v.setDescription(in.getDescription());
        v.setSourceType(in.getSourceType());
        v.setVideoUrl(in.getVideoUrl());
        v.setBvid(in.getBvid());
        v.setBiliPage(in.getBiliPage());
        v.setCoverUrl(in.getCoverUrl());
        v.setDurationSec(in.getDurationSec());
        v.setWidth(in.getWidth());
        v.setHeight(in.getHeight());
        v.setTagName(in.getTagName());
        v.setTakenAt(in.getTakenAt());
        v.setPublished(in.getPublished() == null ? Boolean.TRUE : in.getPublished());
        if (in.getSortOrder() != null) {
            v.setSortOrder(in.getSortOrder());
        }
        videoService.updateById(v);
        return Result.ok(v);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable long id) {
        videoService.removeById(id);
        return Result.ok();
    }

    @PutMapping("/sort")
    public Result<Void> reorder(@RequestBody List<SortItem> items) {
        videoService.reorder(items);
        return Result.ok();
    }
}
