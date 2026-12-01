package com.evilcat.scrapbook.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.evilcat.scrapbook.common.PageResult;
import com.evilcat.scrapbook.common.Result;
import com.evilcat.scrapbook.entity.DiaryEntry;
import com.evilcat.scrapbook.service.DiaryService;

/** 前台日记接口：只看得到已发表的。 */
@RestController
@RequestMapping("/api/diary")
public class DiaryController {

    public record DiaryDetail(DiaryEntry entry, DiaryEntry prev, DiaryEntry next) {
    }

    private final DiaryService diaryService;

    public DiaryController(DiaryService diaryService) {
        this.diaryService = diaryService;
    }

    @GetMapping
    public Result<PageResult<DiaryEntry>> list(@RequestParam(defaultValue = "1") long page,
                                               @RequestParam(defaultValue = "9") long size,
                                               @RequestParam(required = false) Integer year) {
        return Result.ok(diaryService.pagePublished(page, size, year));
    }

    @GetMapping("/years")
    public Result<List<Integer>> years() {
        return Result.ok(diaryService.years());
    }

    @GetMapping("/{id}")
    public Result<DiaryDetail> detail(@PathVariable long id) {
        DiaryEntry entry = diaryService.getPublishedOrThrow(id);
        DiaryEntry prev = diaryService.lambdaQuery()
                .eq(DiaryEntry::getPublished, true)
                .lt(DiaryEntry::getDiaryDate, entry.getDiaryDate())
                .orderByDesc(DiaryEntry::getDiaryDate).orderByDesc(DiaryEntry::getId)
                .last("LIMIT 1").one();
        DiaryEntry next = diaryService.lambdaQuery()
                .eq(DiaryEntry::getPublished, true)
                .gt(DiaryEntry::getDiaryDate, entry.getDiaryDate())
                .orderByAsc(DiaryEntry::getDiaryDate).orderByAsc(DiaryEntry::getId)
                .last("LIMIT 1").one();
        return Result.ok(new DiaryDetail(entry, prev, next));
    }

    @PostMapping("/{id}/like")
    public Result<Integer> like(@PathVariable long id) {
        return Result.ok(diaryService.like(id));
    }
}
