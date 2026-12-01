package com.evilcat.scrapbook.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.evilcat.scrapbook.common.BusinessException;
import com.evilcat.scrapbook.entity.Sticker;
import com.evilcat.scrapbook.mapper.StickerMapper;

@Service
public class StickerService extends ServiceImpl<StickerMapper, Sticker> {

    public List<Sticker> listAll() {
        return lambdaQuery().orderByAsc(Sticker::getSortOrder).orderByAsc(Sticker::getId).list();
    }

    public Sticker getOrThrow(long id) {
        Sticker s = getById(id);
        if (s == null) {
            throw new BusinessException(404, "这张贴纸不存在");
        }
        return s;
    }

    public Sticker incrementDownload(long id) {
        getOrThrow(id);
        lambdaUpdate().setSql("downloads = downloads + 1").eq(Sticker::getId, id).update();
        return getById(id);
    }
}
