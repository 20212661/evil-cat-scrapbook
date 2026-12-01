package com.evilcat.scrapbook.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;

import com.evilcat.scrapbook.config.AppProperties;
import com.evilcat.scrapbook.entity.CatProfile;
import com.evilcat.scrapbook.entity.DiaryEntry;
import com.evilcat.scrapbook.entity.GuestbookMessage;
import com.evilcat.scrapbook.entity.MemoryItem;
import com.evilcat.scrapbook.entity.Photo;
import com.evilcat.scrapbook.entity.Sticker;

/**
 * 首次启动且数据表为空时，写入一组占位示例数据，让网站一打开就有内容。
 * 删掉 backend/data 目录后重启即可重新灌入。
 */
@Service
public class SeedService implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SeedService.class);

    private final AppProperties props;
    private final StorageService storageService;
    private final CatProfileService profileService;
    private final DiaryService diaryService;
    private final PhotoService photoService;
    private final MemoryService memoryService;
    private final StickerService stickerService;
    private final GuestbookService guestbookService;

    public SeedService(AppProperties props, StorageService storageService, CatProfileService profileService,
                       DiaryService diaryService, PhotoService photoService, MemoryService memoryService,
                       StickerService stickerService, GuestbookService guestbookService) {
        this.props = props;
        this.storageService = storageService;
        this.profileService = profileService;
        this.diaryService = diaryService;
        this.photoService = photoService;
        this.memoryService = memoryService;
        this.stickerService = stickerService;
        this.guestbookService = guestbookService;
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        if (!props.seed().enabled() || diaryService.count() > 0) {
            return;
        }
        copySeedImages();
        seedProfile();
        seedDiary();
        seedPhotos();
        seedMemories();
        seedStickers();
        seedGuestbook();
        log.info("已写入占位示例数据：日记 {} 篇、照片 {} 张、纪念 {} 条、贴纸 {} 张",
                diaryService.count(), photoService.count(), memoryService.count(), stickerService.count());
    }

    /** 把 classpath 里的占位插画拷到上传目录，之后的访问路径和真实上传的文件完全一致。 */
    private void copySeedImages() throws IOException {
        Path target = storageService.root().resolve("seed");
        Files.createDirectories(target);
        Resource[] resources = new PathMatchingResourcePatternResolver().getResources("classpath*:seed/*.svg");
        for (Resource r : resources) {
            Path dest = target.resolve(r.getFilename());
            if (!Files.exists(dest)) {
                try (InputStream in = r.getInputStream()) {
                    Files.copy(in, dest);
                }
            }
        }
    }

    private static String img(String name) {
        return "/uploads/seed/" + name + ".svg";
    }

    private static String stk(String name) {
        return "/stickers/" + name + ".svg";
    }

    private void seedProfile() {
        CatProfile p = new CatProfile();
        p.setName("邪恶小猫咪");
        p.setEnglishName("Little Evil Cat");
        p.setAvatarUrl(img("avatar"));
        p.setProfession("职业捣蛋鬼");
        p.setHobbies("吃饭和睡觉");
        p.setLifeGoal("拥有吃不完的罐头。");
        p.setCatchphrase("喵？（假装无辜）");
        p.setBio("一只被捡回家的狸花猫。白天睡觉，晚上跑酷，专治各种整齐。最爱主人，但绝不承认。");
        p.setPersonalityTags("傲娇,吃货,拆家小能手,粘人精（仅限半夜）,纸箱收藏家");
        p.setFavoriteThings("罐头、纸箱、阳光、主人的键盘");
        p.setFearThings("吸尘器、洗澡水、关着的门");
        p.setBirthday("2024-03-15");
        p.setUpdatedAt(LocalDateTime.now());
        profileService.upsert(p);
    }

    private void diary(String date, String mood, String weather, String image, String title, String content,
                       boolean published, String layoutJson) {
        DiaryEntry e = new DiaryEntry();
        e.setDiaryDate(LocalDate.parse(date));
        e.setTitle(title);
        e.setContent(content);
        e.setMood(mood);
        e.setWeather(weather);
        e.setMediaType(image == null ? "none" : "image");
        e.setMediaUrl(image);
        e.setLayoutJson(layoutJson);
        e.setPublished(published);
        e.setLikes(3 + (int) (Math.random() * 40));
        e.setCreatedAt(e.getDiaryDate().atTime(21, 30));
        e.setUpdatedAt(e.getCreatedAt());
        diaryService.save(e);
    }

    private void seedDiary() {
        diary("2026-12-01", "😴", "☁️", img("sleeping"), "今天睡了很久很久",
                "睡觉才是猫生头等大事。\n\n早上在床尾睡，中午挪到沙发，下午跟着太阳挪到了飘窗。主人叫我，我假装听不见。\n\n当一只猫，专注是很重要的。",
                true, LAYOUT_SLEEPING);
        diary("2026-11-30", "😺", "☀️", img("box"), "发现了新的秘密基地",
                "这个纸箱现在归我了。\n\n主人刚拆完快递，我就进去了。她想把箱子扔掉？想都别想。",
                true, LAYOUT_BOX);
        diary("2026-11-28", "😈", "🌧️", img("cup"), "把桌上的杯子推下去了",
                "不是故意的。\n\n好吧，是故意的。我只是想看看它会不会掉下去。\n\n它掉了。主人的表情比杯子摔碎的声音还好笑。", true, null);
        diary("2026-11-25", "🤪", "🌙", img("zoomies"), "凌晨三点跑酷",
                "从卧室到客厅，从客厅到卧室，来回十七趟。\n\n主人开灯的时候，我已经假装睡了好久了。", true, null);
        diary("2026-11-20", "😐", "☁️", img("wall"), "盯着墙看了半小时",
                "主人跟着我一起看，看了十分钟。她什么都没看到。我什么都没看到。\n\n但我们必须盯着。", true, null);
        diary("2026-11-16", "😾", "💧", img("bath"), "洗澡 = 世界末日",
                "今天被迫洗澡了。\n\n湿哒哒的我很丑，主人居然还拍照。这张照片不允许存在。", true, null);
        diary("2026-11-10", "😻", "🌆", img("window"), "主人回来了！",
                "我在窗口等了一下午。\n\n听到钥匙声的那一刻，我假装不在意地走过去，然后在门口蹭了她的腿十下。", true, null);
        diary("2026-11-03", "😋", "🍗", img("loaf"), "新罐头测评",
                "今天开了新口味：金枪鱼配鸡肉。\n\n评分：四颗半爪。扣半颗是因为太快吃完了。", true, null);
        diary("2026-10-28", "😴", "☀️", img("sunbeam"), "阳光是最好的被子",
                "在地板的阳光里睡了一整个下午。\n\n醒来的时候阳光走了，我也走了。", true, null);
        diary("2026-10-20", "😎", "🍃", img("bug"), "抓到了一只小虫子",
                "一只小飞虫，在我面前晃了三圈。\n\n第四圈的时候它就不晃了。主人尖叫的样子很给我面子。", true, null);
        diary("2026-09-15", "🥱", "☀️", img("stretch"), "早上要伸一个大大的懒腰",
                "从前爪尖到尾巴尖，一寸都不能落下。\n\n伸完懒腰再决定今天在哪里睡。", true, null);
        diary("2025-12-25", "😲", "❄️", img("window"), "第一次见到雪",
                "窗外白了一片。\n\n我拍了一下午玻璃，一粒都没拍到。爪子很冷，心更冷。", true, null);
        diary("2025-10-01", "😌", "☁️", img("loaf"), "国庆假期主人没出门，很好",
                "她七天都在家。\n\n我睡了七天的她。", true, null);
        diary("2026-12-01", "📝", "🌤️", null, "（草稿）今天想写但还没想好",
                "这是一篇还没发表的草稿，只有后台能看到。在后台点「发表」后才会出现在前台。", false, null);
    }

    private void photo(String title, String backNote, String image, String tag, String date, double rotation,
                       int w, int h, int order) {
        Photo p = new Photo();
        p.setTitle(title);
        p.setBackNote(backNote);
        p.setUrl(img(image));
        p.setTagName(tag);
        p.setTakenAt(LocalDate.parse(date));
        p.setRotation(rotation);
        p.setWidth(w);
        p.setHeight(h);
        p.setLikes(2 + (int) (Math.random() * 30));
        p.setSortOrder(order);
        p.setCreatedAt(LocalDateTime.now());
        photoService.save(p);
    }

    private void seedPhotos() {
        int i = 0;
        photo("这就是本喵！", "主人偷拍的照片，我很上镜。", "yawn", "日常", "2026-11-24", 2.5, 600, 750, i++);
        photo("睡成一条面包", "沙发是我的。她坐哪儿是她的选择。", "loaf", "睡觉", "2026-11-18", -3, 800, 600, i++);
        photo("纸箱霸主", "这个箱子我睡了一周，谁也别想扔。", "box", "捣蛋", "2026-11-30", 1.5, 800, 600, i++);
        photo("餐桌惨案现场", "杯子：卒。", "cup", "捣蛋", "2026-11-28", -2, 800, 600, i++);
        photo("下午三点的阳光", "地板是我晒太阳的第二选择，第一选择是键盘。", "sunbeam", "睡觉", "2026-10-28", 3, 800, 600, i++);
        photo("窗台放哨", "今天看到了三只麻雀，一只都没抓到。", "window", "日常", "2026-11-10", -1.5, 800, 600, i++);
        photo("湿猫不猫", "不许笑。", "bath", "日常", "2026-11-16", 2, 800, 600, i++);
        photo("功夫猫", "每天早上都要拉伸，专业的那种。", "stretch", "日常", "2026-09-15", -3.5, 800, 600, i++);
        photo("虫子猎人", "战利品被主人扔了，不满意。", "bug", "捣蛋", "2026-10-20", 1, 800, 600, i++);
        photo("夜跑冠军", "凌晨 3:00，无人能挡。", "zoomies", "捣蛋", "2026-11-25", -2.5, 800, 600, i++);
        photo("盯墙十级学者", "你们人类是看不见的。", "wall", "日常", "2026-11-20", 3.5, 800, 600, i++);
        photo("生日快乐本喵", "罐头蛋糕，猫界米其林。", "birthday", "日常", "2026-03-15", -1, 800, 600, i++);
    }

    private void memory(String title, String type, String date, String image, String desc) {
        MemoryItem m = new MemoryItem();
        m.setTitle(title);
        m.setMilestoneType(type);
        m.setMemoryDate(LocalDate.parse(date));
        m.setPhotoUrl(img(image));
        m.setDescription(desc);
        m.setSortOrder(0);
        m.setCreatedAt(LocalDateTime.now());
        memoryService.save(m);
    }

    private void seedMemories() {
        memory("第一次见面", "first_meeting", "2024-05-20", "kitten",
                "一个下雨天，纸箱里瑟瑟发抖的小团子冲我喵了一声。就是你了。");
        memory("到家第一天", "first_home", "2024-06-01", "first-home",
                "躲进床底下一天没出来，半夜偷偷吃光了碗里的粮。");
        memory("第一次剪指甲惨案", "other", "2024-07-20", "nails",
                "两个人、一条浴巾、无数根被抓花的胳膊。");
        memory("第一个生日", "birthday", "2025-03-15", "birthday",
                "罐头蛋糕，猫界米其林。她唱生日歌跑调，我没介意。");
        memory("学会了开门", "growth", "2025-08-08", "door",
                "从那天起，家里再无隐私可言。");
        memory("正式加冕为床的主人", "growth", "2026-01-01", "loaf",
                "她终于承认了：这张床是我的，她只是借睡。");
    }

    private void sticker(String name, String mood, String file) {
        Sticker s = new Sticker();
        s.setName(name);
        s.setMood(mood);
        s.setImageUrl(stk(file));
        s.setDownloads(10 + (int) (Math.random() * 300));
        s.setSortOrder((int) stickerService.count());
        stickerService.save(s);
    }

    private void seedStickers() {
        sticker("本喵觉得可以", "点赞", "thumbs-up");
        sticker("哼！", "生气", "angry");
        sticker("睡着了别吵", "睡觉", "sleep");
        sticker("勉强爱你一下", "开心", "heart");
        sticker("不是故意的", "捣蛋", "knock-cup");
        sticker("箱子是我的", "捣蛋", "box");
        sticker("小鱼干！", "吃货", "fish");
        sticker("喵~", "打招呼", "wave");
        sticker("生日快乐", "庆祝", "birthday");
        sticker("猫爪盖章", "点赞", "paw");
        sticker("喵？", "日常", "meow");
        sticker("跑酷时间", "捣蛋", "zoomies");
        sticker("委屈巴巴", "难过", "sad");
        sticker("略略略", "得意", "smug");
        sticker("闪亮本喵", "开心", "star");
    }

    private void seedGuestbook() {
        String[][] rows = {
                {"隔壁的橘猫", "隔窗观察你很久了，推杯子的姿势很专业，改天交流一下。", "postcard", "2026-11-29T20:15:00"},
                {"铲屎官的同事", "你主人上班的时候老是在看你的照片，工资都是你的罐头钱。", "letter", "2026-11-22T12:40:00"},
                {"路过的正常人", "请问你们家还缺猫吗？会敲代码的那种。", "note", "2026-11-10T23:05:00"},
                {"妈妈", "下次洗澡不许再抓我了，听见没有。", "letter", "2026-10-31T09:00:00"},
        };
        for (String[] r : rows) {
            GuestbookMessage m = new GuestbookMessage();
            m.setNickname(r[0]);
            m.setContent(r[1]);
            m.setLetterStyle(r[2]);
            m.setApproved(true);
            m.setCreatedAt(LocalDateTime.parse(r[3]));
            if ("妈妈".equals(r[0])) {
                m.setReply("没听见。喵。");
            }
            guestbookService.save(m);
        }
    }

    // ------------------------------------------------------------------
    // 两篇预置的手账布局（Fabric.js JSON），让首次打开就能看到编辑器的成品效果。
    // 页面尺寸 720 × 960，与后台编辑器一致。
    // ------------------------------------------------------------------

    private static final String HAND_FONT = "'Ma Shan Zheng', 'STKaiti', KaiTi, cursive";
    private static final String BODY_FONT = "'ZCOOL KuaiLe', 'Microsoft YaHei', sans-serif";

    private static final String LAYOUT_SLEEPING = """
            {
              "version": "6.9.1",
              "background": "#F6F0E4",
              "objects": [
                {"type":"rect","left":96,"top":52,"width":528,"height":430,"fill":"#FFFDF8","angle":-2,"rx":2,"shadow":"rgba(81,66,59,0.28) 6px 10px 16px"},
                {"type":"image","src":"/uploads/seed/sleeping.svg","left":120,"top":76,"width":800,"height":600,"scaleX":0.6,"scaleY":0.6,"angle":-2},
                {"type":"rect","left":296,"top":30,"width":128,"height":34,"fill":"rgba(219,163,160,0.78)","angle":-6},
                {"type":"rect","left":86,"top":448,"width":110,"height":30,"fill":"rgba(168,181,154,0.78)","angle":42},
                {"type":"textbox","text":"今天睡了很久很久","left":84,"top":522,"width":560,"fontSize":46,"fontFamily":"%HAND%","fill":"#51423B","splitByGrapheme":true,"lineHeight":1.2},
                {"type":"textbox","text":"睡觉才是猫生头等大事。","left":86,"top":600,"width":540,"fontSize":28,"fontFamily":"%BODY%","fill":"#51423B","splitByGrapheme":true,"lineHeight":1.6},
                {"type":"textbox","text":"早上在床尾睡，中午挪到沙发，下午跟着太阳挪到了飘窗。主人叫我，我假装听不见。\\n当一只猫，专注是很重要的。","left":86,"top":656,"width":520,"fontSize":22,"fontFamily":"%BODY%","fill":"#6B615A","splitByGrapheme":true,"lineHeight":1.7},
                {"type":"image","src":"/stickers/sleep.svg","left":522,"top":752,"width":240,"height":240,"scaleX":0.7,"scaleY":0.7,"angle":8},
                {"type":"rect","left":74,"top":846,"width":210,"height":56,"fill":"transparent","stroke":"#DBA3A0","strokeWidth":3,"angle":-6,"rx":8},
                {"type":"textbox","text":"12.01 · 星期二","left":92,"top":858,"width":190,"fontSize":28,"fontFamily":"%HAND%","fill":"#DBA3A0","angle":-6}
              ]
            }
            """.replace("%HAND%", HAND_FONT).replace("%BODY%", BODY_FONT);

    private static final String LAYOUT_BOX = """
            {
              "version": "6.9.1",
              "background": "#F6F0E4",
              "objects": [
                {"type":"textbox","text":"发现了新的\\n秘密基地","left":78,"top":64,"width":560,"fontSize":54,"fontFamily":"%HAND%","fill":"#51423B","splitByGrapheme":true,"lineHeight":1.15},
                {"type":"rect","left":84,"top":330,"width":552,"height":414,"fill":"#FFFDF8","angle":2,"rx":2,"shadow":"rgba(81,66,59,0.28) 6px 10px 16px"},
                {"type":"image","src":"/uploads/seed/box.svg","left":108,"top":354,"width":800,"height":600,"scaleX":0.63,"scaleY":0.63,"angle":2},
                {"type":"rect","left":300,"top":312,"width":130,"height":34,"fill":"rgba(168,181,154,0.8)","angle":4},
                {"type":"image","src":"/stickers/box.svg","left":66,"top":772,"width":240,"height":240,"scaleX":0.75,"scaleY":0.75,"angle":-8},
                {"type":"textbox","text":"这个纸箱现在归我了。","left":268,"top":800,"width":400,"fontSize":30,"fontFamily":"%HAND%","fill":"#51423B","splitByGrapheme":true,"lineHeight":1.3},
                {"type":"rect","left":494,"top":862,"width":170,"height":54,"fill":"transparent","stroke":"#DBA3A0","strokeWidth":3,"angle":-5,"rx":8},
                {"type":"textbox","text":"11.30 · 星期一","left":508,"top":873,"width":160,"fontSize":26,"fontFamily":"%HAND%","fill":"#DBA3A0","angle":-5}
              ]
            }
            """.replace("%HAND%", HAND_FONT).replace("%BODY%", BODY_FONT);
}
