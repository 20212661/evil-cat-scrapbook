package com.evilcat.scrapbook.controller.admin;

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
import com.evilcat.scrapbook.entity.Sticker;
import com.evilcat.scrapbook.service.StickerService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/stickers")
public class AdminStickerController {

    private final StickerService stickerService;

    public AdminStickerController(StickerService stickerService) {
        this.stickerService = stickerService;
    }

    @GetMapping
    public Result<List<Sticker>> list() {
        return Result.ok(stickerService.listAll());
    }

    @PostMapping
    public Result<Sticker> create(@Valid @RequestBody Sticker in) {
        in.setId(null);
        if (in.getDownloads() == null) {
            in.setDownloads(0);
        }
        if (in.getSortOrder() == null) {
            in.setSortOrder((int) stickerService.count());
        }
        stickerService.save(in);
        return Result.ok(in);
    }

    @PutMapping("/{id}")
    public Result<Sticker> update(@PathVariable long id, @Valid @RequestBody Sticker in) {
        Sticker s = stickerService.getOrThrow(id);
        s.setName(in.getName());
        s.setMood(in.getMood());
        s.setImageUrl(in.getImageUrl());
        s.setSortOrder(in.getSortOrder() == null ? 0 : in.getSortOrder());
        stickerService.updateById(s);
        return Result.ok(s);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable long id) {
        stickerService.removeById(id);
        return Result.ok();
    }
}
