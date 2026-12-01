package com.evilcat.scrapbook.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.evilcat.scrapbook.common.BusinessException;
import com.evilcat.scrapbook.common.PageResult;
import com.evilcat.scrapbook.config.AppProperties;
import com.evilcat.scrapbook.entity.GuestbookMessage;
import com.evilcat.scrapbook.mapper.GuestbookMessageMapper;

@Service
public class GuestbookService extends ServiceImpl<GuestbookMessageMapper, GuestbookMessage> {

    private final AppProperties props;

    public GuestbookService(AppProperties props) {
        this.props = props;
    }

    public PageResult<GuestbookMessage> pageApproved(long page, long size) {
        LambdaQueryWrapper<GuestbookMessage> q = Wrappers.<GuestbookMessage>lambdaQuery()
                .eq(GuestbookMessage::getApproved, true)
                .orderByDesc(GuestbookMessage::getId);
        return PageResult.of(page(new Page<>(Math.max(1, page), Math.min(Math.max(1, size), 100)), q));
    }

    public PageResult<GuestbookMessage> pageAdmin(long page, long size, Boolean approved) {
        LambdaQueryWrapper<GuestbookMessage> q = Wrappers.<GuestbookMessage>lambdaQuery()
                .eq(approved != null, GuestbookMessage::getApproved, approved)
                .orderByDesc(GuestbookMessage::getId);
        return PageResult.of(page(new Page<>(Math.max(1, page), Math.min(Math.max(1, size), 100)), q));
    }

    public long pendingCount() {
        return lambdaQuery().eq(GuestbookMessage::getApproved, false).count();
    }

    public GuestbookMessage submit(GuestbookMessage in) {
        in.setId(null);
        in.setApproved(props.guestbook().autoApprove());
        in.setReply(null);
        if (!StringUtils.hasText(in.getLetterStyle())) {
            in.setLetterStyle("letter");
        }
        in.setCreatedAt(LocalDateTime.now());
        save(in);
        return in;
    }

    public GuestbookMessage getOrThrow(long id) {
        GuestbookMessage m = getById(id);
        if (m == null) {
            throw new BusinessException(404, "这封信不存在");
        }
        return m;
    }
}
