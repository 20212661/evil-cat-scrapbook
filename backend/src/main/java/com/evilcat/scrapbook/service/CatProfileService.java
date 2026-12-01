package com.evilcat.scrapbook.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.evilcat.scrapbook.entity.CatProfile;
import com.evilcat.scrapbook.mapper.CatProfileMapper;

@Service
public class CatProfileService extends ServiceImpl<CatProfileMapper, CatProfile> {

    /** 全站只有一份资料；没有就返回空对象，前端按占位内容展示。 */
    public CatProfile get() {
        CatProfile p = lambdaQuery().orderByAsc(CatProfile::getId).last("LIMIT 1").one();
        return p != null ? p : new CatProfile();
    }

    public CatProfile upsert(CatProfile in) {
        CatProfile current = get();
        current.setName(in.getName());
        current.setEnglishName(in.getEnglishName());
        current.setAvatarUrl(in.getAvatarUrl());
        current.setProfession(in.getProfession());
        current.setHobbies(in.getHobbies());
        current.setLifeGoal(in.getLifeGoal());
        current.setCatchphrase(in.getCatchphrase());
        current.setBio(in.getBio());
        current.setPersonalityTags(in.getPersonalityTags());
        current.setFavoriteThings(in.getFavoriteThings());
        current.setFearThings(in.getFearThings());
        current.setBirthday(in.getBirthday());
        current.setUpdatedAt(LocalDateTime.now());
        saveOrUpdate(current);
        return current;
    }
}
