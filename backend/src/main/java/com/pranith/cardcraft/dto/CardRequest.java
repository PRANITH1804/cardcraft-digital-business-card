package com.pranith.cardcraft.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Link fields only accept http(s) URLs, which also prevents "javascript:" links
 * from ever being stored and rendered on a public card.
 */
public record CardRequest(
        @NotBlank(message = "Full name is required")
        @Size(max = 80, message = "Full name must be at most 80 characters")
        String fullName,

        @Size(max = 100, message = "Job title must be at most 100 characters")
        String jobTitle,

        @Size(max = 100, message = "Company must be at most 100 characters")
        String company,

        @Email(message = "Email must be a valid address")
        @Size(max = 120, message = "Email must be at most 120 characters")
        String email,

        @Pattern(regexp = "^$|^[+0-9()\\-\\s]{6,25}$", message = "Phone may contain digits, spaces, +, - and parentheses (6-25 characters)")
        String phone,

        @Size(max = 200, message = "Website must be at most 200 characters")
        @Pattern(regexp = "^$|^https?://\\S+$", message = "Website must start with http:// or https://")
        String website,

        @Size(max = 200, message = "LinkedIn must be at most 200 characters")
        @Pattern(regexp = "^$|^https?://\\S+$", message = "LinkedIn must start with http:// or https://")
        String linkedin,

        @Size(max = 200, message = "GitHub must be at most 200 characters")
        @Pattern(regexp = "^$|^https?://\\S+$", message = "GitHub must start with http:// or https://")
        String github,

        @Size(max = 100, message = "Location must be at most 100 characters")
        String location,

        @Size(max = 300, message = "Bio must be at most 300 characters")
        String bio,

        @Pattern(regexp = "^$|^#[0-9a-fA-F]{6}$", message = "Theme color must be a hex color like #2563eb")
        String themeColor
) {
}
