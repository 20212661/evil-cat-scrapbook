package com.evilcat.scrapbook.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.evilcat.scrapbook.common.Result;
import com.evilcat.scrapbook.entity.CatVideo;
import com.evilcat.scrapbook.service.VideoService;

/** 猫咪影院的只读接口。 */
@RestController
@RequestMapping("/api/videos")
public class VideoController {

    private final VideoService videoService;

    public VideoController(VideoService videoService) {
        this.videoService = videoService;
    }

    @GetMapping
    public Result<List<CatVideo>> list() {
        return Result.ok(videoService.listPublished());
    }

    @PostMapping("/{id}/like")
    public Result<Integer> like(@PathVariable long id) {
        return Result.ok(videoService.like(id));
    }
}
