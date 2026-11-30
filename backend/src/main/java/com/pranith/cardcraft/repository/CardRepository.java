package com.pranith.cardcraft.repository;

import com.pranith.cardcraft.model.AppUser;
import com.pranith.cardcraft.model.Card;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CardRepository extends JpaRepository<Card, Long> {

    List<Card> findByOwnerOrderByUpdatedAtDesc(AppUser owner);

    Optional<Card> findByIdAndOwner(Long id, AppUser owner);

    Optional<Card> findBySlug(String slug);

    boolean existsBySlug(String slug);
}
