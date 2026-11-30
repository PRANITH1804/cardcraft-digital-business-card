package com.pranith.cardcraft.dto;

import com.pranith.cardcraft.model.Card;

import java.time.Instant;

public record CardResponse(
        Long id,
        String slug,
        String fullName,
        String jobTitle,
        String company,
        String email,
        String phone,
        String website,
        String linkedin,
        String github,
        String location,
        String bio,
        String themeColor,
        String avatarUrl,
        String shareUrl,
        Instant createdAt,
        Instant updatedAt
) {
    public static CardResponse from(Card c, String publicBaseUrl) {
        return new CardResponse(
                c.getId(), c.getSlug(), c.getFullName(), c.getJobTitle(), c.getCompany(),
                c.getEmail(), c.getPhone(), c.getWebsite(), c.getLinkedin(), c.getGithub(),
                c.getLocation(), c.getBio(), c.getThemeColor(), c.getAvatarUrl(),
                publicBaseUrl + "/c/" + c.getSlug(),
                c.getCreatedAt(), c.getUpdatedAt());
    }
}
