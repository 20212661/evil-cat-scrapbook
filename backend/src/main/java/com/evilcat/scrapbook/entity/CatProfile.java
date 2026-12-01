package com.evilcat.scrapbook.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

/** 关于本喵：全站只有一行。 */
@TableName("cat_profile")
public class CatProfile {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String englishName;
    private String avatarUrl;
    private String profession;
    private String hobbies;
    private String lifeGoal;
    private String catchphrase;
    private String bio;
    /** 逗号分隔的性格标签 */
    private String personalityTags;
    private String favoriteThings;
    private String fearThings;
    private String birthday;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEnglishName() { return englishName; }
    public void setEnglishName(String englishName) { this.englishName = englishName; }
    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
    public String getProfession() { return profession; }
    public void setProfession(String profession) { this.profession = profession; }
    public String getHobbies() { return hobbies; }
    public void setHobbies(String hobbies) { this.hobbies = hobbies; }
    public String getLifeGoal() { return lifeGoal; }
    public void setLifeGoal(String lifeGoal) { this.lifeGoal = lifeGoal; }
    public String getCatchphrase() { return catchphrase; }
    public void setCatchphrase(String catchphrase) { this.catchphrase = catchphrase; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public String getPersonalityTags() { return personalityTags; }
    public void setPersonalityTags(String personalityTags) { this.personalityTags = personalityTags; }
    public String getFavoriteThings() { return favoriteThings; }
    public void setFavoriteThings(String favoriteThings) { this.favoriteThings = favoriteThings; }
    public String getFearThings() { return fearThings; }
    public void setFearThings(String fearThings) { this.fearThings = fearThings; }
    public String getBirthday() { return birthday; }
    public void setBirthday(String birthday) { this.birthday = birthday; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
