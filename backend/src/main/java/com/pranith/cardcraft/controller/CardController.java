package com.pranith.cardcraft.controller;

import com.pranith.cardcraft.dto.CardRequest;
import com.pranith.cardcraft.dto.CardResponse;
import com.pranith.cardcraft.service.CardService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/** Authenticated endpoints: a user can only ever see and change their own cards. */
@RestController
@RequestMapping("/api/cards")
public class CardController {

    private final CardService cardService;

    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @GetMapping
    public List<CardResponse> listMine(Authentication auth) {
        return cardService.listMine(auth.getName());
    }

    @GetMapping("/{id}")
    public CardResponse get(Authentication auth, @PathVariable Long id) {
        return cardService.getMine(auth.getName(), id);
    }

    @PostMapping
    public ResponseEntity<CardResponse> create(Authentication auth, @Valid @RequestBody CardRequest request) {
        CardResponse created = cardService.create(auth.getName(), request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public CardResponse update(Authentication auth, @PathVariable Long id, @Valid @RequestBody CardRequest request) {
        return cardService.update(auth.getName(), id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(Authentication auth, @PathVariable Long id) {
        cardService.delete(auth.getName(), id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(path = "/{id}/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public CardResponse uploadAvatar(Authentication auth, @PathVariable Long id,
                                     @RequestParam("file") MultipartFile file) {
        return cardService.uploadAvatar(auth.getName(), id, file);
    }
}
