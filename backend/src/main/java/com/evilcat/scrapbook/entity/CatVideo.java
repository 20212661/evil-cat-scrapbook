package com.evilcat.scrapbook.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 猫咪影院里的一段视频。
 * sourceType = upload：videoUrl 是上传到本站的文件；sourceType = bilibili：只存 BV 号和分 P，前台嵌入 B 站播放器。
 */
@TableName("cat_video")
public class CatVideo {

    public static final String SOURCE_UPLOAD = "upload";
    public static final String SOURCE_BILIBILI = "bilibili";

    @TableId(type = IdType.AUTO)
    private Long id;

    @NotBlank(message = "视频标题不能为空")
    @Size(max = 200)
    private String title;

    @Size(max = 1000)
    private String description;

    private String sourceType = SOURCE_UPLOAD;

    @Size(max = 512)
    private String videoUrl;

    @Size(max = 300)
    private String bvid;

    private Integer biliPage = 1;

    @Size(max = 512)
    private String coverUrl;

    /** 时长（秒），上传时由浏览器读出来 */
    private Integer durationSec;
    private Integer width;
    private Integer height;
    private String tagName;
    private LocalDate takenAt;
    private Integer likes = 0;
    private Integer sortOrder = 0;
    private Boolean published = true;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getSourceType() { return sourceType; }
    public void setSourceType(String sourceType) { this.sourceType = sourceType; }
    public String getVideoUrl() { return videoUrl; }
    public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }
    public String getBvid() { return bvid; }
    public void setBvid(String bvid) { this.bvid = bvid; }
    public Integer getBiliPage() { return biliPage; }
    public void setBiliPage(Integer biliPage) { this.biliPage = biliPage; }
    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }
    public Integer getDurationSec() { return durationSec; }
    public void setDurationSec(Integer durationSec) { this.durationSec = durationSec; }
    public Integer getWidth() { return width; }
    public void setWidth(Integer width) { this.width = width; }
    public Integer getHeight() { return height; }
    public void setHeight(Integer height) { this.height = height; }
    public String getTagName() { return tagName; }
    public void setTagName(String tagName) { this.tagName = tagName; }
    public LocalDate getTakenAt() { return takenAt; }
    public void setTakenAt(LocalDate takenAt) { this.takenAt = takenAt; }
    public Integer getLikes() { return likes; }
    public void setLikes(Integer likes) { this.likes = likes; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    public Boolean getPublished() { return published; }
    public void setPublished(Boolean published) { this.published = published; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
