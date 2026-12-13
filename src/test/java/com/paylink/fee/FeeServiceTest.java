package com.paylink.fee;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FeeServiceTest {

    @Mock
    private PromotionService promotionService;

    @InjectMocks
    private FeeService feeService;

    @Test
    void shouldCalculateFixedFeeForElectricity() {
        BigDecimal fee = feeService.calculateFee(
                "ELECTRICITY", new BigDecimal("100"));
        assertEquals(0, fee.compareTo(new BigDecimal("2.50")));
    }

    @Test
    void shouldCalculateFixedFeeForWater() {
        BigDecimal fee = feeService.calculateFee(
                "WATER", new BigDecimal("100"));
        assertEquals(0, fee.compareTo(new BigDecimal("2.50")));
    }

    @Test
    void shouldCalculateMobilePercentageFee() {
        BigDecimal fee = feeService.calculateFee(
                "MOBILE", new BigDecimal("200"));
        assertEquals(0, fee.compareTo(new BigDecimal("3.00")));
    }

    @Test
    void shouldApplyMinimumMobileFee() {
        BigDecimal fee = feeService.calculateFee(
                "MOBILE", new BigDecimal("20"));
        assertEquals(0, fee.compareTo(new BigDecimal("1.00")));
    }

    @Test
    void shouldCalculateInternetFeeAtThreshold() {
        BigDecimal fee = feeService.calculateFee(
                "INTERNET", new BigDecimal("200"));
        assertEquals(0, fee.compareTo(new BigDecimal("2.00")));
    }

    @Test
    void shouldCalculateHigherInternetFeeAboveThreshold() {
        BigDecimal fee = feeService.calculateFee(
                "INTERNET", new BigDecimal("200.01"));
        assertEquals(0, fee.compareTo(new BigDecimal("4.00")));
    }

    @Test
    void shouldCalculateAgentCommission() {
        BigDecimal commission = feeService.calculateAgentCommission(
                new BigDecimal("2.50"));
        assertEquals(0, commission.compareTo(new BigDecimal("1.00")));
    }

    @Test
    void shouldRejectUnsupportedCategory() {
        assertThrows(IllegalArgumentException.class,
                () -> feeService.calculateFee(
                        "UNKNOWN", new BigDecimal("100")));
    }

    @Test
    void shouldRejectZeroAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> feeService.calculateFee(
                        "MOBILE", BigDecimal.ZERO));
    }

    @Test
    void shouldReturnZeroFeeWhenPromotionIsActive() {
        LocalDate date = LocalDate.of(2026, 12, 13);

        when(promotionService.hasActivePromotion(1L, date))
                .thenReturn(true);

        BigDecimal fee = feeService.calculateFee(
                1L, "ELECTRICITY", new BigDecimal("100"), date);

        assertEquals(0, fee.compareTo(BigDecimal.ZERO));
    }

    @Test
    void shouldCalculateNormalFeeWhenPromotionIsInactive() {
        LocalDate date = LocalDate.of(2026, 12, 13);

        when(promotionService.hasActivePromotion(1L, date))
                .thenReturn(false);

        BigDecimal fee = feeService.calculateFee(
                1L, "ELECTRICITY", new BigDecimal("100"), date);

        assertEquals(0, fee.compareTo(new BigDecimal("2.50")));
    }
}
