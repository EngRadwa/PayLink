package com.paylink.fee;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Map;

@Service
public class FeeService {

    private static final BigDecimal AGENT_COMMISSION_RATE =
            new BigDecimal("0.40");

    private final PromotionService promotionService;

    private final Map<String, FeeStrategy> strategies = Map.of(
            "ELECTRICITY", new FixedFeeStrategy(),
            "WATER", new FixedFeeStrategy(),
            "MOBILE", new MobileFeeStrategy(),
            "INTERNET", new InternetFeeStrategy()
    );

    public FeeService(PromotionService promotionService) {
        this.promotionService = promotionService;
    }

    public BigDecimal calculateFee(String category, BigDecimal amount) {
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Category is required");
        }

        FeeStrategy strategy = strategies.get(category.toUpperCase(Locale.ROOT));

        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported biller category");
        }

        return strategy.calculateFee(amount);
    }

    public BigDecimal calculateFee(Long billerId, String category,
            BigDecimal amount, LocalDate date) {

        if (billerId == null) {
            throw new IllegalArgumentException("Biller ID is required");
        }

        if (date == null) {
            throw new IllegalArgumentException("Date is required");
        }

        if (promotionService.hasActivePromotion(billerId, date)) {
            return BigDecimal.ZERO.setScale(2);
        }

        return calculateFee(category, amount);
    }

    public BigDecimal calculateAgentCommission(BigDecimal fee) {
        if (fee == null || fee.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Fee cannot be negative");
        }

        return fee.multiply(AGENT_COMMISSION_RATE)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
