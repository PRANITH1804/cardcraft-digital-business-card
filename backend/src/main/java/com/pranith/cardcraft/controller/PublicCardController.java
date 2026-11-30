package com.pranith.cardcraft.controller;

import com.pranith.cardcraft.dto.CardResponse;
import com.pranith.cardcraft.model.Card;
import com.pranith.cardcraft.service.CardService;
import com.pranith.cardcraft.service.QrCodeService;
import com.pranith.cardcraft.service.VCardService;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

/** Public endpoints used by the shareable card page and the QR code. No login required. */
@RestController
@RequestMapping("/api/public/cards")
public class PublicCardController {

    private final CardService cardService;
    private final QrCodeService qrCodeService;
    private final VCardService vCardService;

    public PublicCardController(CardService cardService, QrCodeService qrCodeService, VCardService vCardService) {
        this.cardService = cardService;
        this.qrCodeService = qrCodeService;
        this.vCardService = vCardService;
    }

    @GetMapping("/{slug}")
    public CardResponse get(@PathVariable String slug) {
        return cardService.getPublic(slug);
    }

    /** PNG QR code that links to the card's public page. */
    @GetMapping(value = "/{slug}/qr", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> qr(@PathVariable String slug,
                                     @RequestParam(defaultValue = "320") int size) {
        Card card = cardService.getPublicCard(slug);
        byte[] png = qrCodeService.generatePng(cardService.shareUrl(card.getSlug()), size);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(Duration.ofHours(1)).cachePublic())
                .contentType(MediaType.IMAGE_PNG)
                .body(png);
    }

    /** Downloadable .vcf contact file ("Save to contacts"). */
    @GetMapping(value = "/{slug}/vcard", produces = "text/vcard")
    public ResponseEntity<byte[]> vcard(@PathVariable String slug) {
        Card card = cardService.getPublicCard(slug);
        byte[] body = vCardService.build(card).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("contact-" + card.getSlug() + ".vcf").build().toString())
                .contentType(MediaType.parseMediaType("text/vcard;charset=UTF-8"))
                .body(body);
    }
}
