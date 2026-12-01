package com.evilcat.scrapbook.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.evilcat.scrapbook.common.BusinessException;
import com.evilcat.scrapbook.common.SortItem;
import com.evilcat.scrapbook.entity.Photo;
import com.evilcat.scrapbook.mapper.PhotoMapper;

@Service
public class PhotoService extends ServiceImpl<PhotoMapper, Photo> {

    public List<Photo> listAll() {
        return lambdaQuery().orderByAsc(Photo::getSortOrder).orderByAsc(Photo::getId).list();
    }

    public Photo getOrThrow(long id) {
        Photo p = getById(id);
        if (p == null) {
            throw new BusinessException(404, "这张照片不存在");
        }
        return p;
    }

    public int like(long id) {
        getOrThrow(id);
        lambdaUpdate().setSql("likes = likes + 1").eq(Photo::getId, id).update();
        return getById(id).getLikes();
    }

    public void reorder(List<SortItem> items) {
        for (SortItem item : items) {
            if (item.id() != null && item.sortOrder() != null) {
                lambdaUpdate().set(Photo::getSortOrder, item.sortOrder()).eq(Photo::getId, item.id()).update();
            }
        }
    }
}
