package com.paylink.fee;

import com.paylink.biller.Biller;
import com.paylink.biller.BillerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class PromotionService {

    private final PromotionRepository promotionRepository;
    private final BillerRepository billerRepository;

    public PromotionService(PromotionRepository promotionRepository,
            BillerRepository billerRepository) {
        this.promotionRepository = promotionRepository;
        this.billerRepository = billerRepository;
    }

    @Transactional
    public Promotion createPromotion(Long billerId,
            LocalDate startDate, LocalDate endDate) {

        Biller biller = billerRepository.findById(billerId)
                .orElseThrow(() -> new IllegalArgumentException("Biller not found"));

        Promotion promotion = new Promotion(biller, startDate, endDate);

        return promotionRepository.save(promotion);
    }

    public boolean hasActivePromotion(Long billerId, LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Date is required");
        }

        return promotionRepository.findByBillerIdAndActiveTrue(billerId)
                .stream()
                .anyMatch(promotion -> promotion.isActiveOn(date));
    }

    @Transactional
    public void deactivatePromotion(Long promotionId) {
        Promotion promotion = promotionRepository.findById(promotionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Promotion not found"));

        promotion.deactivate();
    }
}
