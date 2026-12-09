package com.evilcat.scrapbook.service;

import java.util.List;
import java.util.Map;

/**
 * 内置的 12 张表情包贴纸（frontend/public/stickers/ 里的透明底 PNG）。
 * 首次启动写示例数据、以及给旧数据库换贴纸，都从这里取，保证两边一致。
 */
public final class BuiltinStickers {

    /** 一张内置贴纸：名字、情绪标签、文件名（不带后缀）、图片像素宽高。 */
    public record Item(String name, String mood, String file, int width, int height) {
        public String url() {
            return "/stickers/" + file + ".png";
        }
    }

    public static final List<Item> ALL = List.of(
            new Item("闪亮本喵", "开心", "shine", 361, 357),
            new Item("勉强爱你一下", "开心", "heart", 376, 356),
            new Item("本喵是皇上", "得意", "king", 384, 355),
            new Item("喵？", "日常", "huh", 377, 347),
            new Item("睡着了别吵", "睡觉", "sleep", 386, 329),
            new Item("本喵觉得可以", "点赞", "thumbs-up", 358, 318),
            new Item("本喵在忙", "打工", "laptop", 428, 341),
            new Item("今天也很帅", "开心", "bowtie", 382, 338),
            new Item("变成小鱼干", "吃货", "fish", 400, 313),
            new Item("干饭喵", "吃货", "bread", 329, 306),
            new Item("委屈巴巴", "难过", "sad", 378, 321),
            new Item("箱子是我的", "捣蛋", "box", 405, 312));

    /**
     * 换成 PNG 之前那批脚本画的 SVG 贴纸（已经从仓库删掉），按意思对应到新贴纸。
     * paw.svg（猫爪印章）还在，不需要换。
     */
    public static final Map<String, String> LEGACY_TO_NEW = Map.ofEntries(
            Map.entry("angry", "huh"),
            Map.entry("birthday", "shine"),
            Map.entry("box", "box"),
            Map.entry("fish", "fish"),
            Map.entry("heart", "heart"),
            Map.entry("knock-cup", "box"),
            Map.entry("meow", "huh"),
            Map.entry("sad", "sad"),
            Map.entry("sleep", "sleep"),
            Map.entry("smug", "king"),
            Map.entry("star", "shine"),
            Map.entry("thumbs-up", "thumbs-up"),
            Map.entry("wave", "thumbs-up"),
            Map.entry("zoomies", "box"));

    public static Item byFile(String file) {
        return ALL.stream().filter(i -> i.file().equals(file)).findFirst().orElseThrow();
    }

    private BuiltinStickers() {
    }
}
