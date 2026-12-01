package com.evilcat.scrapbook.service;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.evilcat.scrapbook.common.BusinessException;
import com.evilcat.scrapbook.entity.MemoryItem;
import com.evilcat.scrapbook.mapper.MemoryItemMapper;

@Service
public class MemoryService extends ServiceImpl<MemoryItemMapper, MemoryItem> {

    /** 按时间正序，方便画成一条成长时间线。 */
    public List<MemoryItem> listAll() {
        return lambdaQuery().orderByAsc(MemoryItem::getMemoryDate).orderByAsc(MemoryItem::getSortOrder).list();
    }

    public MemoryItem getOrThrow(long id) {
        MemoryItem m = getById(id);
        if (m == null) {
            throw new BusinessException(404, "这条纪念不存在");
        }
        return m;
    }

    /** 随机翻出一张历史回忆；一条都没有时返回 null。 */
    public MemoryItem random() {
        long n = count();
        if (n == 0) {
            return null;
        }
        int offset = ThreadLocalRandom.current().nextInt((int) n);
        return lambdaQuery().last("LIMIT 1 OFFSET " + offset).one();
    }
}
