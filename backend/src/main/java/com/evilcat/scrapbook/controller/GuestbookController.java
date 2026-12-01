package com.evilcat.scrapbook.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.evilcat.scrapbook.common.PageResult;
import com.evilcat.scrapbook.common.Result;
import com.evilcat.scrapbook.entity.GuestbookMessage;
import com.evilcat.scrapbook.service.GuestbookService;

import jakarta.validation.Valid;

/** 猫咪信箱：访客投信、查看已贴出来的信。 */
@RestController
@RequestMapping("/api/guestbook")
public class GuestbookController {

    private final GuestbookService guestbookService;

    public GuestbookController(GuestbookService guestbookService) {
        this.guestbookService = guestbookService;
    }

    @GetMapping
    public Result<PageResult<GuestbookMessage>> list(@RequestParam(defaultValue = "1") long page,
                                                     @RequestParam(defaultValue = "10") long size) {
        return Result.ok(guestbookService.pageApproved(page, size));
    }

    @PostMapping
    public Result<GuestbookMessage> submit(@Valid @RequestBody GuestbookMessage message) {
        return Result.ok(guestbookService.submit(message));
    }
}
