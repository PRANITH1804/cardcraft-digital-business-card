package com.pranith.cardcraft.service;

import com.pranith.cardcraft.dto.CardRequest;
import com.pranith.cardcraft.dto.CardResponse;
import com.pranith.cardcraft.exception.ApiExceptions.BadRequestException;
import com.pranith.cardcraft.exception.ApiExceptions.ResourceNotFoundException;
import com.pranith.cardcraft.model.AppUser;
import com.pranith.cardcraft.model.Card;
import com.pranith.cardcraft.repository.CardRepository;
import com.pranith.cardcraft.repository.UserRepository;
import com.pranith.cardcraft.storage.StorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class CardService {

    private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of("image/png", "image/jpeg", "image/webp");
    private static final long MAX_IMAGE_BYTES = 2L * 1024 * 1024;
    private static final String DEFAULT_THEME = "#2563eb";

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final StorageService storageService;
    private final String publicBaseUrl;

    public CardService(CardRepository cardRepository,
                       UserRepository userRepository,
                       StorageService storageService,
                       @Value("${app.public-base-url}") String publicBaseUrl) {
        this.cardRepository = cardRepository;
        this.userRepository = userRepository;
        this.storageService = storageService;
        this.publicBaseUrl = publicBaseUrl;
    }

    @Transactional(readOnly = true)
    public List<CardResponse> listMine(String ownerEmail) {
        AppUser owner = owner(ownerEmail);
        return cardRepository.findByOwnerOrderByUpdatedAtDesc(owner).stream()
                .map(c -> CardResponse.from(c, publicBaseUrl))
                .toList();
    }

    @Transactional(readOnly = true)
    public CardResponse getMine(String ownerEmail, Long id) {
        return CardResponse.from(findOwned(ownerEmail, id), publicBaseUrl);
    }

    @Transactional
    public CardResponse create(String ownerEmail, CardRequest request) {
        Card card = new Card();
        card.setOwner(owner(ownerEmail));
        card.setSlug(newSlug());
        apply(card, request);
        return CardResponse.from(cardRepository.saveAndFlush(card), publicBaseUrl);
    }

    @Transactional
    public CardResponse update(String ownerEmail, Long id, CardRequest request) {
        Card card = findOwned(ownerEmail, id);
        apply(card, request);
        return CardResponse.from(cardRepository.saveAndFlush(card), publicBaseUrl);
    }

    @Transactional
    public void delete(String ownerEmail, Long id) {
        cardRepository.delete(findOwned(ownerEmail, id));
    }

    @Transactional
    public CardResponse uploadAvatar(String ownerEmail, Long id, MultipartFile file) {
        Card card = findOwned(ownerEmail, id);
        validateImage(file);
        card.setAvatarUrl(storageService.storeImage(file));
        return CardResponse.from(cardRepository.saveAndFlush(card), publicBaseUrl);
    }

    @Transactional(readOnly = true)
    public Card getPublicCard(String slug) {
        return cardRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found"));
    }

    @Transactional(readOnly = true)
    public CardResponse getPublic(String slug) {
        return CardResponse.from(getPublicCard(slug), publicBaseUrl);
    }

    public String shareUrl(String slug) {
        return publicBaseUrl + "/c/" + slug;
    }

    // ---------- helpers ----------

    private AppUser owner(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    /** Returns 404 (not 403) for cards owned by someone else so card ids cannot be probed. */
    private Card findOwned(String ownerEmail, Long id) {
        return cardRepository.findByIdAndOwner(id, owner(ownerEmail))
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with id " + id));
    }

    private void validateImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please choose an image file to upload");
        }
        if (file.getSize() > MAX_IMAGE_BYTES) {
            throw new BadRequestException("Image must be 2 MB or smaller");
        }
        if (file.getContentType() == null || !ALLOWED_IMAGE_TYPES.contains(file.getContentType())) {
            throw new BadRequestException("Only PNG, JPEG or WebP images are allowed");
        }
    }

    private String newSlug() {
        String slug;
        do {
            slug = UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        } while (cardRepository.existsBySlug(slug));
        return slug;
    }

    private void apply(Card card, CardRequest r) {
        card.setFullName(r.fullName().trim());
        card.setJobTitle(blankToNull(r.jobTitle()));
        card.setCompany(blankToNull(r.company()));
        card.setEmail(blankToNull(r.email()));
        card.setPhone(blankToNull(r.phone()));
        card.setWebsite(blankToNull(r.website()));
        card.setLinkedin(blankToNull(r.linkedin()));
        card.setGithub(blankToNull(r.github()));
        card.setLocation(blankToNull(r.location()));
        card.setBio(blankToNull(r.bio()));
        card.setThemeColor(r.themeColor() == null || r.themeColor().isBlank() ? DEFAULT_THEME : r.themeColor());
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
