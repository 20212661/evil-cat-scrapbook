package com.evilcat.scrapbook.controller.admin;

import java.util.Map;

import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.evilcat.scrapbook.common.PageResult;
import com.evilcat.scrapbook.common.Result;
import com.evilcat.scrapbook.entity.GuestbookMessage;
import com.evilcat.scrapbook.service.GuestbookService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/guestbook")
public class AdminGuestbookController {

    private final GuestbookService guestbookService;

    public AdminGuestbookController(GuestbookService guestbookService) {
        this.guestbookService = guestbookService;
    }

    @GetMapping
    public Result<PageResult<GuestbookMessage>> page(@RequestParam(defaultValue = "1") long page,
                                                     @RequestParam(defaultValue = "10") long size,
                                                     @RequestParam(required = false) Boolean approved) {
        return Result.ok(guestbookService.pageAdmin(page, size, approved));
    }

    @GetMapping("/pending-count")
    public Result<Map<String, Long>> pendingCount() {
        return Result.ok(Map.of("pending", guestbookService.pendingCount()));
    }

    /** 审核：可改 approved / reply，也能顺手改错别字。 */
    @PutMapping("/{id}")
    public Result<GuestbookMessage> update(@PathVariable long id, @Valid @RequestBody GuestbookMessage in) {
        GuestbookMessage m = guestbookService.getOrThrow(id);
        m.setNickname(in.getNickname());
        m.setContent(in.getContent());
        m.setLetterStyle(StringUtils.hasText(in.getLetterStyle()) ? in.getLetterStyle() : "letter");
        m.setApproved(Boolean.TRUE.equals(in.getApproved()));
        m.setReply(in.getReply());
        guestbookService.updateById(m);
        return Result.ok(m);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable long id) {
        guestbookService.removeById(id);
        return Result.ok();
    }
}
