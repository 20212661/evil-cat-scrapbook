package com.evilcat.scrapbook.controller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.evilcat.scrapbook.common.Result;
import com.evilcat.scrapbook.entity.CatProfile;
import com.evilcat.scrapbook.entity.CatVideo;
import com.evilcat.scrapbook.entity.DiaryEntry;
import com.evilcat.scrapbook.entity.Photo;
import com.evilcat.scrapbook.service.CatProfileService;
import com.evilcat.scrapbook.service.DiaryService;
import com.evilcat.scrapbook.service.MemoryService;
import com.evilcat.scrapbook.service.PhotoService;
import com.evilcat.scrapbook.service.StickerService;
import com.evilcat.scrapbook.service.VideoService;

/** 前台站点级接口：猫咪资料、首页聚合数据。 */
@RestController
@RequestMapping("/api")
public class SiteController {

    public record HomeData(CatProfile profile, List<DiaryEntry> recentDiaries, List<Photo> photos,
                           List<CatVideo> videos, Map<String, Long> stats) {
    }

    private final CatProfileService profileService;
    private final DiaryService diaryService;
    private final PhotoService photoService;
    private final MemoryService memoryService;
    private final StickerService stickerService;
    private final VideoService videoService;

    public SiteController(CatProfileService profileService, DiaryService diaryService, PhotoService photoService,
                          MemoryService memoryService, StickerService stickerService, VideoService videoService) {
        this.profileService = profileService;
        this.diaryService = diaryService;
        this.photoService = photoService;
        this.memoryService = memoryService;
        this.stickerService = stickerService;
        this.videoService = videoService;
    }

    @GetMapping("/profile")
    public Result<CatProfile> profile() {
        return Result.ok(profileService.get());
    }

    @GetMapping("/home")
    public Result<HomeData> home() {
        List<Photo> photos = photoService.listAll();
        if (photos.size() > 8) {
            photos = photos.subList(0, 8);
        }
        long published = diaryService.lambdaQuery().eq(DiaryEntry::getPublished, true).count();
        Map<String, Long> stats = Map.of(
                "diaryCount", published,
                "photoCount", photoService.count(),
                "memoryCount", memoryService.count(),
                "stickerCount", stickerService.count(),
                "videoCount", videoService.lambdaQuery().eq(CatVideo::getPublished, true).count());
        return Result.ok(new HomeData(profileService.get(), diaryService.recent(2), photos, videoService.recent(3),
                stats));
    }
}
