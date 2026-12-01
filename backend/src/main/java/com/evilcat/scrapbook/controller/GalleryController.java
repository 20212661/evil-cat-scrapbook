package com.evilcat.scrapbook.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.evilcat.scrapbook.common.Result;
import com.evilcat.scrapbook.entity.Photo;
import com.evilcat.scrapbook.entity.Sticker;
import com.evilcat.scrapbook.entity.MemoryItem;
import com.evilcat.scrapbook.service.MemoryService;
import com.evilcat.scrapbook.service.PhotoService;
import com.evilcat.scrapbook.service.StickerService;

/** 照片墙、成长纪念册、表情包的只读接口。 */
@RestController
@RequestMapping("/api")
public class GalleryController {

    private final PhotoService photoService;
    private final MemoryService memoryService;
    private final StickerService stickerService;

    public GalleryController(PhotoService photoService, MemoryService memoryService, StickerService stickerService) {
        this.photoService = photoService;
        this.memoryService = memoryService;
        this.stickerService = stickerService;
    }

    // ----- 照片墙 -----

    @GetMapping("/photos")
    public Result<List<Photo>> photos() {
        return Result.ok(photoService.listAll());
    }

    @PostMapping("/photos/{id}/like")
    public Result<Integer> likePhoto(@PathVariable long id) {
        return Result.ok(photoService.like(id));
    }

    // ----- 成长纪念册 -----

    @GetMapping("/memories")
    public Result<List<MemoryItem>> memories() {
        return Result.ok(memoryService.listAll());
    }

    @GetMapping("/memories/random")
    public Result<MemoryItem> randomMemory() {
        return Result.ok(memoryService.random());
    }

    // ----- 表情包 -----

    @GetMapping("/stickers")
    public Result<List<Sticker>> stickers() {
        return Result.ok(stickerService.listAll());
    }

    @PostMapping("/stickers/{id}/download")
    public Result<Sticker> download(@PathVariable long id) {
        return Result.ok(stickerService.incrementDownload(id));
    }
}
