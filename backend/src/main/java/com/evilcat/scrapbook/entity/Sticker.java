package com.evilcat.scrapbook.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 专属猫咪表情包贴纸。 */
@TableName("sticker")
public class Sticker {

    @TableId(type = IdType.AUTO)
    private Long id;

    @NotBlank(message = "贴纸名字不能为空")
    @Size(max = 100)
    private String name;

    /** 表达的情绪：开心 / 生气 / 点赞 …… */
    private String mood;

    @NotBlank(message = "贴纸图片不能为空")
    @Size(max = 512)
    private String imageUrl;

    private Integer downloads = 0;
    private Integer sortOrder = 0;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getMood() { return mood; }
    public void setMood(String mood) { this.mood = mood; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public Integer getDownloads() { return downloads; }
    public void setDownloads(Integer downloads) { this.downloads = downloads; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
}
