package com.evilcat.scrapbook.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 照片墙里的拍立得：backNote 是翻到背面看到的手写记录。 */
@TableName("photo")
public class Photo {

    @TableId(type = IdType.AUTO)
    private Long id;

    @NotBlank(message = "照片标题不能为空")
    @Size(max = 200)
    private String title;

    @Size(max = 1000)
    private String backNote;

    @NotBlank(message = "照片地址不能为空")
    @Size(max = 512)
    private String url;

    private LocalDate takenAt;
    /** 分类标签，例如 睡觉 / 捣蛋 / 日常 */
    private String tagName;
    /** 贴在墙上时预先倾斜的角度（度） */
    private Double rotation = 0.0;
    private Integer width;
    private Integer height;
    private Integer likes = 0;
    private Integer sortOrder = 0;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getBackNote() { return backNote; }
    public void setBackNote(String backNote) { this.backNote = backNote; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public LocalDate getTakenAt() { return takenAt; }
    public void setTakenAt(LocalDate takenAt) { this.takenAt = takenAt; }
    public String getTagName() { return tagName; }
    public void setTagName(String tagName) { this.tagName = tagName; }
    public Double getRotation() { return rotation; }
    public void setRotation(Double rotation) { this.rotation = rotation; }
    public Integer getWidth() { return width; }
    public void setWidth(Integer width) { this.width = width; }
    public Integer getHeight() { return height; }
    public void setHeight(Integer height) { this.height = height; }
    public Integer getLikes() { return likes; }
    public void setLikes(Integer likes) { this.likes = likes; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
