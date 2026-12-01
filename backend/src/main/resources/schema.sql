-- 邪恶小猫咪的手账 · 建表脚本
-- 同时兼容 MySQL 与 H2（MySQL 兼容模式），重复执行不会报错。

CREATE TABLE IF NOT EXISTS cat_profile (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    name             VARCHAR(64)   NOT NULL,
    english_name     VARCHAR(64),
    avatar_url       VARCHAR(512),
    profession       VARCHAR(128),
    hobbies          VARCHAR(255),
    life_goal        VARCHAR(255),
    catchphrase      VARCHAR(255),
    bio              TEXT,
    personality_tags VARCHAR(512),
    favorite_things  VARCHAR(512),
    fear_things      VARCHAR(512),
    birthday         VARCHAR(32),
    updated_at       TIMESTAMP
);

CREATE TABLE IF NOT EXISTS diary_entry (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    diary_date   DATE          NOT NULL,
    title        VARCHAR(200)  NOT NULL,
    content      TEXT,
    mood         VARCHAR(32),
    weather      VARCHAR(32),
    media_type   VARCHAR(16)   DEFAULT 'none',
    media_url    VARCHAR(512),
    preview_url  VARCHAR(512),
    layout_json  LONGTEXT,
    likes        INT           DEFAULT 0 NOT NULL,
    published    BOOLEAN       DEFAULT FALSE NOT NULL,
    created_at   TIMESTAMP,
    updated_at   TIMESTAMP
);

CREATE TABLE IF NOT EXISTS photo (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    title        VARCHAR(200)  NOT NULL,
    back_note    VARCHAR(1000),
    url          VARCHAR(512)  NOT NULL,
    taken_at     DATE,
    tag_name     VARCHAR(64),
    rotation     DOUBLE        DEFAULT 0,
    width        INT,
    height       INT,
    likes        INT           DEFAULT 0 NOT NULL,
    sort_order   INT           DEFAULT 0,
    created_at   TIMESTAMP
);

CREATE TABLE IF NOT EXISTS memory_item (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    title           VARCHAR(200) NOT NULL,
    memory_date     DATE,
    description     TEXT,
    photo_url       VARCHAR(512),
    milestone_type  VARCHAR(32),
    sort_order      INT          DEFAULT 0,
    created_at      TIMESTAMP
);

CREATE TABLE IF NOT EXISTS sticker (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    mood        VARCHAR(64),
    image_url   VARCHAR(512) NOT NULL,
    downloads   INT          DEFAULT 0 NOT NULL,
    sort_order  INT          DEFAULT 0
);

CREATE TABLE IF NOT EXISTS guestbook_message (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    nickname     VARCHAR(64)   NOT NULL,
    content      VARCHAR(2000) NOT NULL,
    letter_style VARCHAR(32),
    approved     BOOLEAN       DEFAULT FALSE NOT NULL,
    reply        VARCHAR(1000),
    created_at   TIMESTAMP
);

-- 猫咪影院：上传的视频文件，或者 B 站视频（只存 BV 号，前台嵌入播放器）
CREATE TABLE IF NOT EXISTS cat_video (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    title         VARCHAR(200)  NOT NULL,
    description   VARCHAR(1000),
    source_type   VARCHAR(16)   DEFAULT 'upload' NOT NULL,
    video_url     VARCHAR(512),
    bvid          VARCHAR(32),
    bili_page     INT           DEFAULT 1,
    cover_url     VARCHAR(512),
    duration_sec  INT,
    width         INT,
    height        INT,
    tag_name      VARCHAR(64),
    taken_at      DATE,
    likes         INT           DEFAULT 0 NOT NULL,
    sort_order    INT           DEFAULT 0,
    published     BOOLEAN       DEFAULT TRUE NOT NULL,
    created_at    TIMESTAMP
);
