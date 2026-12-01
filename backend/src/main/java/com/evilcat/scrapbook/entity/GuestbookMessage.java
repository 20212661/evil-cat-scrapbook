package com.evilcat.scrapbook.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 猫咪信箱里的一封信。默认不显示，后台审核通过后才会贴出来。 */
@TableName("guestbook_message")
public class GuestbookMessage {

    @TableId(type = IdType.AUTO)
    private Long id;

    @NotBlank(message = "要署名哦，本喵想知道是谁写的")
    @Size(max = 64)
    private String nickname;

    @NotBlank(message = "信纸是空白的")
    @Size(max = 2000, message = "写得太长了，一张信纸装不下")
    private String content;

    /** letter / postcard / note：前端据此决定用哪种纸张样式展示 */
    private String letterStyle = "letter";

    private Boolean approved = false;
    private String reply;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getLetterStyle() { return letterStyle; }
    public void setLetterStyle(String letterStyle) { this.letterStyle = letterStyle; }
    public Boolean getApproved() { return approved; }
    public void setApproved(Boolean approved) { this.approved = approved; }
    public String getReply() { return reply; }
    public void setReply(String reply) { this.reply = reply; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
