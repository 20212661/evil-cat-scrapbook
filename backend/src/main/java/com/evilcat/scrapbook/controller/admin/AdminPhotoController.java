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
import com.evilcat.scrapbook.entity.Photo;
import com.evilcat.scrapbook.service.PhotoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/photos")
public class AdminPhotoController {

    private final PhotoService photoService;

    public AdminPhotoController(PhotoService photoService) {
        this.photoService = photoService;
    }

    @GetMapping
    public Result<List<Photo>> list() {
        return Result.ok(photoService.listAll());
    }

    @PostMapping
    public Result<Photo> create(@Valid @RequestBody Photo in) {
        in.setId(null);
        if (in.getRotation() == null) {
            in.setRotation(0.0);
        }
        if (in.getLikes() == null) {
            in.setLikes(0);
        }
        if (in.getSortOrder() == null) {
            in.setSortOrder((int) photoService.count());
        }
        in.setCreatedAt(LocalDateTime.now());
        photoService.save(in);
        return Result.ok(in);
    }

    @PutMapping("/{id}")
    public Result<Photo> update(@PathVariable long id, @Valid @RequestBody Photo in) {
        Photo p = photoService.getOrThrow(id);
        p.setTitle(in.getTitle());
        p.setBackNote(in.getBackNote());
        p.setUrl(in.getUrl());
        p.setTakenAt(in.getTakenAt());
        p.setTagName(in.getTagName());
        p.setRotation(in.getRotation() == null ? 0.0 : in.getRotation());
        p.setWidth(in.getWidth());
        p.setHeight(in.getHeight());
        p.setSortOrder(in.getSortOrder());
        photoService.updateById(p);
        return Result.ok(p);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable long id) {
        photoService.removeById(id);
        return Result.ok();
    }

    /** 拖拽排序后整体提交。 */
    @PutMapping("/sort")
    public Result<Void> reorder(@RequestBody List<SortItem> items) {
        photoService.reorder(items);
        return Result.ok();
    }
}
