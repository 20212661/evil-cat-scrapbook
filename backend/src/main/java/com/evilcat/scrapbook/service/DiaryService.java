package com.evilcat.scrapbook.service;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.evilcat.scrapbook.common.BusinessException;
import com.evilcat.scrapbook.common.PageResult;
import com.evilcat.scrapbook.entity.DiaryEntry;
import com.evilcat.scrapbook.mapper.DiaryEntryMapper;

@Service
public class DiaryService extends ServiceImpl<DiaryEntryMapper, DiaryEntry> {

    private static long clampPage(long page) {
        return Math.max(1, page);
    }

    private static long clampSize(long size) {
        return Math.min(Math.max(1, size), 100);
    }

    public PageResult<DiaryEntry> pagePublished(long page, long size, Integer year) {
        LambdaQueryWrapper<DiaryEntry> q = Wrappers.<DiaryEntry>lambdaQuery()
                .eq(DiaryEntry::getPublished, true)
                .apply(year != null, "YEAR(diary_date) = {0}", year)
                .orderByDesc(DiaryEntry::getDiaryDate)
                .orderByDesc(DiaryEntry::getId);
        return PageResult.of(page(new Page<>(clampPage(page), clampSize(size)), q));
    }

    public PageResult<DiaryEntry> pageAdmin(long page, long size, String keyword, Boolean published) {
        String kw = StringUtils.hasText(keyword) ? keyword.trim() : null;
        LambdaQueryWrapper<DiaryEntry> q = Wrappers.<DiaryEntry>lambdaQuery()
                .eq(published != null, DiaryEntry::getPublished, published)
                .and(kw != null, w -> w.like(DiaryEntry::getTitle, kw).or().like(DiaryEntry::getContent, kw))
                .orderByDesc(DiaryEntry::getDiaryDate)
                .orderByDesc(DiaryEntry::getId);
        return PageResult.of(page(new Page<>(clampPage(page), clampSize(size)), q));
    }

    public List<DiaryEntry> recent(int limit) {
        return lambdaQuery()
                .eq(DiaryEntry::getPublished, true)
                .orderByDesc(DiaryEntry::getDiaryDate)
                .orderByDesc(DiaryEntry::getId)
                .last("LIMIT " + limit)
                .list();
    }

    public List<Integer> years() {
        return lambdaQuery()
                .select(DiaryEntry::getDiaryDate)
                .eq(DiaryEntry::getPublished, true)
                .list().stream()
                .map(e -> e.getDiaryDate().getYear())
                .distinct()
                .sorted(Comparator.reverseOrder())
                .toList();
    }

    public DiaryEntry getPublishedOrThrow(long id) {
        DiaryEntry e = getById(id);
        if (e == null || !Boolean.TRUE.equals(e.getPublished())) {
            throw new BusinessException(404, "这一页日记不存在，或者还没发表");
        }
        return e;
    }

    public DiaryEntry getOrThrow(long id) {
        DiaryEntry e = getById(id);
        if (e == null) {
            throw new BusinessException(404, "这篇日记不存在");
        }
        return e;
    }

    /** 猫爪点个赞，返回最新数量。 */
    public int like(long id) {
        getOrThrow(id);
        lambdaUpdate().setSql("likes = likes + 1").eq(DiaryEntry::getId, id).update();
        return getById(id).getLikes();
    }
}
