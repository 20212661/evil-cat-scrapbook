package com.evilcat.scrapbook.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.evilcat.scrapbook.entity.CatProfile;
import com.evilcat.scrapbook.entity.CatVideo;
import com.evilcat.scrapbook.entity.DiaryEntry;
import com.evilcat.scrapbook.entity.MemoryItem;
import com.evilcat.scrapbook.entity.Sticker;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * 旧贴纸迁移：表情包从脚本画的 SVG 换成了 12 张 PNG，旧 SVG 已经删掉。
 * 已经跑过一段时间的数据库里还存着旧路径（新装的库没有），这里在每次启动时检查并修正：
 * <ul>
 *   <li>表情包表：删掉指向旧 SVG 的那几行，补上还没登记的新贴纸；</li>
 *   <li>手账版式（layoutJson）里贴的旧贴纸：换成意思对应的新贴纸，并按新图的像素重新算缩放，保持原来的位置和大小；</li>
 *   <li>其他存图片地址的字段（日记附件、纪念册照片、视频封面、头像）：直接换成新贴纸。</li>
 * </ul>
 * 没有旧路径时什么都不做，可以放心每次启动都跑。
 */
@Component
@Order(Ordered.LOWEST_PRECEDENCE)
public class LegacyStickerMigration implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(LegacyStickerMigration.class);

    /** 匹配 /stickers/xxx.svg，前面可以带域名（编辑器保存时可能写成完整地址）。 */
    private static final Pattern LEGACY = Pattern.compile("^(?:https?://[^\"\\s]*?)?/stickers/([a-z0-9-]+)\\.svg$");

    private final StickerService stickerService;
    private final DiaryService diaryService;
    private final MemoryService memoryService;
    private final VideoService videoService;
    private final CatProfileService profileService;
    private final ObjectMapper objectMapper;

    public LegacyStickerMigration(StickerService stickerService, DiaryService diaryService, MemoryService memoryService,
                                  VideoService videoService, CatProfileService profileService,
                                  ObjectMapper objectMapper) {
        this.stickerService = stickerService;
        this.diaryService = diaryService;
        this.memoryService = memoryService;
        this.videoService = videoService;
        this.profileService = profileService;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        int stickers = migrateStickerTable();
        int layouts = migrateLayouts();
        int urls = migrateUrlFields();
        if (stickers + layouts + urls > 0) {
            log.info("旧贴纸迁移完成：表情包 {} 处、手账版式 {} 篇、图片地址 {} 处", stickers, layouts, urls);
        }
    }

    /** 旧路径对应的新贴纸；不是旧贴纸（包括还在的 paw.svg）返回 null。 */
    static String replacementFor(String url) {
        if (url == null) {
            return null;
        }
        Matcher m = LEGACY.matcher(url.trim());
        if (!m.matches()) {
            return null;
        }
        String file = BuiltinStickers.LEGACY_TO_NEW.get(m.group(1));
        return file == null ? null : BuiltinStickers.byFile(file).url();
    }

    // ---------- 表情包表 ----------

    private int migrateStickerTable() {
        List<Sticker> all = stickerService.list();
        List<Sticker> stale = all.stream().filter(s -> replacementFor(s.getImageUrl()) != null).toList();
        if (stale.isEmpty()) {
            return 0;
        }
        stickerService.removeByIds(stale.stream().map(Sticker::getId).toList());
        // 只在这次真的清掉了旧贴纸时补新贴纸，避免主人以后手动删掉的新贴纸又被加回来
        Set<String> present = new HashSet<>();
        all.stream().filter(s -> !stale.contains(s)).forEach(s -> present.add(s.getImageUrl()));
        int order = (int) stickerService.count();
        int added = 0;
        for (BuiltinStickers.Item item : BuiltinStickers.ALL) {
            if (present.contains(item.url())) {
                continue;
            }
            Sticker s = new Sticker();
            s.setName(item.name());
            s.setMood(item.mood());
            s.setImageUrl(item.url());
            s.setDownloads(0);
            s.setSortOrder(order++);
            stickerService.save(s);
            added++;
        }
        log.info("表情包：撤下 {} 张旧贴纸，补上 {} 张新贴纸", stale.size(), added);
        return stale.size();
    }

    // ---------- 手账版式 ----------

    private int migrateLayouts() {
        int changed = 0;
        List<DiaryEntry> diaries = diaryService.lambdaQuery()
                .like(DiaryEntry::getLayoutJson, "/stickers/").list();
        for (DiaryEntry d : diaries) {
            String fixed = fixLayout(d.getLayoutJson());
            if (fixed != null) {
                diaryService.lambdaUpdate().set(DiaryEntry::getLayoutJson, fixed).eq(DiaryEntry::getId, d.getId()).update();
                changed++;
            }
        }
        return changed;
    }

    /** 返回修正后的 JSON；没有需要换的贴纸、或者 JSON 解析不了时返回 null（保持原样）。 */
    String fixLayout(String json) {
        if (json == null || !json.contains(".svg")) {
            return null;
        }
        try {
            JsonNode root = objectMapper.readTree(json);
            int n = fixObjects(root);
            return n > 0 ? objectMapper.writeValueAsString(root) : null;
        } catch (Exception e) {
            log.warn("有一篇手账版式解析失败，跳过旧贴纸迁移：{}", e.getMessage());
            return null;
        }
    }

    /** 递归处理 objects 数组（组合 / 印章里也可能嵌着贴纸）。 */
    private int fixObjects(JsonNode node) {
        int n = 0;
        JsonNode objects = node.get("objects");
        if (objects != null && objects.isArray()) {
            for (JsonNode child : objects) {
                if (child instanceof ObjectNode obj) {
                    n += fixImage(obj);
                    n += fixObjects(obj);
                }
            }
        }
        return n;
    }

    /**
     * Fabric 的图片对象里，width/height 既是取图范围又是绘制尺寸，换了像素不同的新图必须一起改。
     * 新图按比例放进旧贴纸原来占的方框里，并让中心点保持不动。
     */
    private int fixImage(ObjectNode obj) {
        JsonNode src = obj.get("src");
        String newUrl = src == null ? null : replacementFor(src.asText());
        if (newUrl == null) {
            return 0;
        }
        BuiltinStickers.Item item = BuiltinStickers.ALL.stream()
                .filter(i -> i.url().equals(newUrl)).findFirst().orElseThrow();
        double oldW = num(obj, "width", 240) * num(obj, "scaleX", 1);
        double oldH = num(obj, "height", 240) * num(obj, "scaleY", 1);
        double scale = Math.min(oldW / item.width(), oldH / item.height());
        double newW = item.width() * scale;
        double newH = item.height() * scale;
        if (!"center".equals(text(obj, "originX"))) {
            obj.put("left", round(num(obj, "left", 0) + (oldW - newW) / 2));
        }
        if (!"center".equals(text(obj, "originY"))) {
            obj.put("top", round(num(obj, "top", 0) + (oldH - newH) / 2));
        }
        obj.put("src", newUrl);
        obj.put("width", item.width());
        obj.put("height", item.height());
        obj.put("scaleX", round(scale));
        obj.put("scaleY", round(scale));
        obj.put("cropX", 0);
        obj.put("cropY", 0);
        return 1;
    }

    private static double num(JsonNode obj, String field, double fallback) {
        JsonNode v = obj.get(field);
        return v != null && v.isNumber() ? v.asDouble() : fallback;
    }

    private static String text(JsonNode obj, String field) {
        JsonNode v = obj.get(field);
        return v == null ? null : v.asText();
    }

    private static double round(double v) {
        return Math.round(v * 10000) / 10000.0;
    }

    // ---------- 其他图片地址字段 ----------

    private int migrateUrlFields() {
        int n = 0;
        for (DiaryEntry d : diaryService.lambdaQuery().like(DiaryEntry::getMediaUrl, "/stickers/").list()) {
            String u = replacementFor(d.getMediaUrl());
            if (u != null) {
                diaryService.lambdaUpdate().set(DiaryEntry::getMediaUrl, u).eq(DiaryEntry::getId, d.getId()).update();
                n++;
            }
        }
        for (MemoryItem m : memoryService.lambdaQuery().like(MemoryItem::getPhotoUrl, "/stickers/").list()) {
            String u = replacementFor(m.getPhotoUrl());
            if (u != null) {
                memoryService.lambdaUpdate().set(MemoryItem::getPhotoUrl, u).eq(MemoryItem::getId, m.getId()).update();
                n++;
            }
        }
        for (CatVideo v : videoService.lambdaQuery().like(CatVideo::getCoverUrl, "/stickers/").list()) {
            String u = replacementFor(v.getCoverUrl());
            if (u != null) {
                videoService.lambdaUpdate().set(CatVideo::getCoverUrl, u).eq(CatVideo::getId, v.getId()).update();
                n++;
            }
        }
        CatProfile p = profileService.get();
        String avatar = p == null ? null : replacementFor(p.getAvatarUrl());
        if (avatar != null) {
            p.setAvatarUrl(avatar);
            profileService.updateById(p);
            n++;
        }
        return n;
    }
}
