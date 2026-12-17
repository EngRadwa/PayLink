package com.paylink.fee;

import com.paylink.biller.Biller;
import com.paylink.biller.BillerRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class PromotionServiceTest {

    @Autowired
    private PromotionService promotionService;

    @Autowired
    private BillerRepository billerRepository;

    @Autowired
    private PromotionRepository promotionRepository;

    @Test
    void shouldCreatePromotion() {
        Biller biller = billerRepository.save(
                new Biller("Test Electricity", "ELECTRICITY"));

        Promotion promotion = promotionService.createPromotion(
                biller.getId(),
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 31));

        assertNotNull(promotion.getId());
        assertTrue(promotion.isActive());
    }

    @Test
    void shouldFindActivePromotionWithinDateRange() {
        Biller biller = billerRepository.save(
                new Biller("Test Water", "WATER"));

        promotionService.createPromotion(
                biller.getId(),
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 31));

        assertTrue(promotionService.hasActivePromotion(
                biller.getId(), LocalDate.of(2026, 12, 13)));
    }

    @Test
    void shouldNotFindPromotionOutsideDateRange() {
        Biller biller = billerRepository.save(
                new Biller("Test Mobile", "MOBILE"));

        promotionService.createPromotion(
                biller.getId(),
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 10));

        assertFalse(promotionService.hasActivePromotion(
                biller.getId(), LocalDate.of(2026, 12, 13)));
    }

    @Test
    void shouldDeactivatePromotion() {
        Biller biller = billerRepository.save(
                new Biller("Test Internet", "INTERNET"));

        Promotion promotion = promotionService.createPromotion(
                biller.getId(),
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 31));

        promotionService.deactivatePromotion(promotion.getId());

        Promotion savedPromotion = promotionRepository
                .findById(promotion.getId())
                .orElseThrow();

        assertFalse(savedPromotion.isActive());
    }

    @Test
    void shouldIncludeStartAndEndDatesInPromotion() {
        Biller biller = billerRepository.save(
                new Biller("Test Biller", "ELECTRICITY"));

        promotionService.createPromotion(
                biller.getId(),
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 31));

        assertTrue(promotionService.hasActivePromotion(
                biller.getId(), LocalDate.of(2026, 12, 1)));

        assertTrue(promotionService.hasActivePromotion(
                biller.getId(), LocalDate.of(2026, 12, 31)));
    }

    @Test
    void shouldRejectInvalidPromotionDates() {
        Biller biller = billerRepository.save(
                new Biller("Test Biller", "WATER"));

        assertThrows(IllegalArgumentException.class, () ->
                promotionService.createPromotion(
                        biller.getId(),
                        LocalDate.of(2026, 12, 31),
                        LocalDate.of(2026, 12, 1)));
    }

    @Test
    void shouldRejectPromotionForNonExistingBiller() {
        assertThrows(IllegalArgumentException.class, () ->
                promotionService.createPromotion(
                        -1L,
                        LocalDate.of(2026, 12, 1),
                        LocalDate.of(2026, 12, 31)));
    }

    @Test
    void shouldRejectNullPromotionDate() {
        assertThrows(IllegalArgumentException.class, () ->
                promotionService.hasActivePromotion(1L, null));
    }

}
