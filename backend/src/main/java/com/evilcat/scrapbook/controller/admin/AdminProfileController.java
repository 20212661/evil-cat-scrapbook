package com.evilcat.scrapbook.controller.admin;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.evilcat.scrapbook.common.Result;
import com.evilcat.scrapbook.entity.CatProfile;
import com.evilcat.scrapbook.service.CatProfileService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@RestController
@RequestMapping("/api/admin/profile")
public class AdminProfileController {

    public record ProfileRequest(
            @NotBlank(message = "猫咪名字不能为空") @Size(max = 64) String name,
            @Size(max = 64) String englishName,
            @Size(max = 512) String avatarUrl,
            @Size(max = 128) String profession,
            @Size(max = 255) String hobbies,
            @Size(max = 255) String lifeGoal,
            @Size(max = 255) String catchphrase,
            String bio,
            @Size(max = 512) String personalityTags,
            @Size(max = 512) String favoriteThings,
            @Size(max = 512) String fearThings,
            @Size(max = 32) String birthday) {
    }

    private final CatProfileService profileService;

    public AdminProfileController(CatProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public Result<CatProfile> get() {
        return Result.ok(profileService.get());
    }

    @PutMapping
    public Result<CatProfile> save(@Valid @RequestBody ProfileRequest in) {
        CatProfile p = new CatProfile();
        p.setName(in.name());
        p.setEnglishName(in.englishName());
        p.setAvatarUrl(in.avatarUrl());
        p.setProfession(in.profession());
        p.setHobbies(in.hobbies());
        p.setLifeGoal(in.lifeGoal());
        p.setCatchphrase(in.catchphrase());
        p.setBio(in.bio());
        p.setPersonalityTags(in.personalityTags());
        p.setFavoriteThings(in.favoriteThings());
        p.setFearThings(in.fearThings());
        p.setBirthday(in.birthday());
        return Result.ok(profileService.upsert(p));
    }
}
