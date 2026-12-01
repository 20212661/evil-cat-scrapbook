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
import com.evilcat.scrapbook.entity.MemoryItem;
import com.evilcat.scrapbook.service.MemoryService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/memories")
public class AdminMemoryController {

    private final MemoryService memoryService;

    public AdminMemoryController(MemoryService memoryService) {
        this.memoryService = memoryService;
    }

    @GetMapping
    public Result<List<MemoryItem>> list() {
        return Result.ok(memoryService.listAll());
    }

    @PostMapping
    public Result<MemoryItem> create(@Valid @RequestBody MemoryItem in) {
        in.setId(null);
        if (in.getSortOrder() == null) {
            in.setSortOrder(0);
        }
        in.setCreatedAt(LocalDateTime.now());
        memoryService.save(in);
        return Result.ok(in);
    }

    @PutMapping("/{id}")
    public Result<MemoryItem> update(@PathVariable long id, @Valid @RequestBody MemoryItem in) {
        MemoryItem m = memoryService.getOrThrow(id);
        m.setTitle(in.getTitle());
        m.setMemoryDate(in.getMemoryDate());
        m.setDescription(in.getDescription());
        m.setPhotoUrl(in.getPhotoUrl());
        m.setMilestoneType(in.getMilestoneType());
        m.setSortOrder(in.getSortOrder() == null ? 0 : in.getSortOrder());
        memoryService.updateById(m);
        return Result.ok(m);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable long id) {
        memoryService.removeById(id);
        return Result.ok();
    }
}
