package com.evilcat.scrapbook.controller.admin;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.evilcat.scrapbook.common.Result;
import com.evilcat.scrapbook.entity.CatVideo;
import com.evilcat.scrapbook.entity.DiaryEntry;
import com.evilcat.scrapbook.entity.GuestbookMessage;
import com.evilcat.scrapbook.entity.Photo;
import com.evilcat.scrapbook.service.DiaryService;
import com.evilcat.scrapbook.service.GuestbookService;
import com.evilcat.scrapbook.service.MemoryService;
import com.evilcat.scrapbook.service.PhotoService;
import com.evilcat.scrapbook.service.StickerService;
import com.evilcat.scrapbook.service.VideoService;

/** 后台仪表盘上的小统计。 */
@RestController
@RequestMapping("/api/admin/stats")
public class AdminStatsController {

    private final DiaryService diaryService;
    private final PhotoService photoService;
    private final MemoryService memoryService;
    private final StickerService stickerService;
    private final GuestbookService guestbookService;
    private final VideoService videoService;

    public AdminStatsController(DiaryService diaryService, PhotoService photoService, MemoryService memoryService,
                                StickerService stickerService, GuestbookService guestbookService,
                                VideoService videoService) {
        this.diaryService = diaryService;
        this.photoService = photoService;
        this.memoryService = memoryService;
        this.stickerService = stickerService;
        this.guestbookService = guestbookService;
        this.videoService = videoService;
    }

    @GetMapping
    public Result<Map<String, Object>> stats() {
        long published = diaryService.lambdaQuery().eq(DiaryEntry::getPublished, true).count();
        long drafts = diaryService.lambdaQuery().eq(DiaryEntry::getPublished, false).count();
        long diaryLikes = diaryService.lambdaQuery().list().stream()
                .mapToLong(e -> e.getLikes() == null ? 0 : e.getLikes()).sum();
        long photoLikes = photoService.lambdaQuery().list().stream()
                .mapToLong(e -> e.getLikes() == null ? 0 : e.getLikes()).sum();
        long videoLikes = videoService.lambdaQuery().list().stream()
                .mapToLong(e -> e.getLikes() == null ? 0 : e.getLikes()).sum();
        return Result.ok(Map.of(
                "publishedDiaries", published,
                "draftDiaries", drafts,
                "photos", photoService.count(),
                "memories", memoryService.count(),
                "stickers", stickerService.count(),
                "videos", videoService.count(),
                "pendingMessages", guestbookService.lambdaQuery().eq(GuestbookMessage::getApproved, false).count(),
                "totalLikes", diaryLikes + photoLikes + videoLikes));
    }
}
