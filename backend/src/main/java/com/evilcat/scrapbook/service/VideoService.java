package com.evilcat.scrapbook.service;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.evilcat.scrapbook.common.BusinessException;
import com.evilcat.scrapbook.common.SortItem;
import com.evilcat.scrapbook.entity.CatVideo;
import com.evilcat.scrapbook.mapper.CatVideoMapper;

@Service
public class VideoService extends ServiceImpl<CatVideoMapper, CatVideo> {

    /** BV 号：BV + 10 位字母数字。 */
    private static final Pattern BVID = Pattern.compile("(BV[0-9A-Za-z]{10})");
    /** 链接里的分 P 参数 ?p=2 */
    private static final Pattern PAGE = Pattern.compile("[?&]p=(\\d{1,3})");

    /** 前台：只列已发表的视频。 */
    public List<CatVideo> listPublished() {
        return lambdaQuery().eq(CatVideo::getPublished, true)
                .orderByAsc(CatVideo::getSortOrder).orderByAsc(CatVideo::getId).list();
    }

    public List<CatVideo> listAll() {
        return lambdaQuery().orderByAsc(CatVideo::getSortOrder).orderByAsc(CatVideo::getId).list();
    }

    /** 首页用：最新拍的几段（按拍摄日期、再按添加顺序倒序）。 */
    public List<CatVideo> recent(int n) {
        return lambdaQuery().eq(CatVideo::getPublished, true)
                .orderByDesc(CatVideo::getTakenAt).orderByDesc(CatVideo::getId)
                .last("LIMIT " + n).list();
    }

    public CatVideo getOrThrow(long id) {
        CatVideo v = getById(id);
        if (v == null) {
            throw new BusinessException(404, "这段视频不存在");
        }
        return v;
    }

    public CatVideo getPublishedOrThrow(long id) {
        CatVideo v = getOrThrow(id);
        if (!Boolean.TRUE.equals(v.getPublished())) {
            throw new BusinessException(404, "这段视频不存在");
        }
        return v;
    }

    public int like(long id) {
        getPublishedOrThrow(id);
        lambdaUpdate().setSql("likes = likes + 1").eq(CatVideo::getId, id).update();
        return getById(id).getLikes();
    }

    public void reorder(List<SortItem> items) {
        for (SortItem item : items) {
            if (item.id() != null && item.sortOrder() != null) {
                lambdaUpdate().set(CatVideo::getSortOrder, item.sortOrder()).eq(CatVideo::getId, item.id()).update();
            }
        }
    }

    /**
     * 校验并整理来源字段：上传的视频必须是本站 /uploads/ 下的文件；
     * B 站视频接受整条链接或单独的 BV 号，统一存成 BV 号 + 分 P。
     */
    public void normalizeSource(CatVideo v) {
        if (CatVideo.SOURCE_BILIBILI.equals(v.getSourceType())) {
            String raw = v.getBvid() == null ? "" : v.getBvid().trim();
            if (raw.contains("b23.tv")) {
                throw new BusinessException("b23.tv 短链接解析不了，请在浏览器里打开后复制地址栏里的完整链接（里面有 BV 号）");
            }
            Matcher m = BVID.matcher(raw);
            if (!m.find()) {
                throw new BusinessException("没找到 BV 号，请贴 B 站视频的完整链接，或者直接填 BV 开头的编号");
            }
            v.setBvid(m.group(1));
            Matcher p = PAGE.matcher(raw);
            int page = p.find() ? Integer.parseInt(p.group(1)) : (v.getBiliPage() == null ? 1 : v.getBiliPage());
            v.setBiliPage(Math.max(1, page));
            v.setVideoUrl(null);
        } else {
            v.setSourceType(CatVideo.SOURCE_UPLOAD);
            String url = v.getVideoUrl();
            if (!StringUtils.hasText(url) || !url.startsWith("/uploads/")) {
                throw new BusinessException("请先上传视频文件");
            }
            v.setBvid(null);
            v.setBiliPage(1);
        }
        if (StringUtils.hasText(v.getCoverUrl()) && !v.getCoverUrl().startsWith("/uploads/")
                && !v.getCoverUrl().startsWith("/stickers/")) {
            throw new BusinessException("封面图片地址不对，请重新上传封面");
        }
    }
}
