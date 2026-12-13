package com.paylink.biller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class BillerServiceTest {

    @Autowired
    private BillerService billerService;

    @Autowired
    private BillerRepository billerRepository;

    @Test
    void shouldAddBiller() {
        Biller biller = billerService.addBiller("Electricity", "ELECTRICITY");

        assertNotNull(biller.getId());
        assertEquals("Electricity", biller.getName());
        assertTrue(biller.isActive());
    }

    @Test
    void shouldRejectDuplicateBillerName() {
        billerService.addBiller("Electricity", "ELECTRICITY");

        assertThrows(IllegalArgumentException.class,
                () -> billerService.addBiller("electricity", "ELECTRICITY"));
    }

    @Test
    void shouldRejectEmptyName() {
        assertThrows(IllegalArgumentException.class,
                () -> billerService.addBiller(" ", "ELECTRICITY"));
    }

    @Test
    void shouldDeactivateAndActivateBiller() {
        Biller biller = billerService.addBiller("Water", "WATER");

        billerService.deactivateBiller(biller.getId());
        assertFalse(billerRepository.findById(biller.getId()).orElseThrow().isActive());

        billerService.activateBiller(biller.getId());
        assertTrue(billerRepository.findById(biller.getId()).orElseThrow().isActive());
    }

    @Test
    void shouldFindActiveBillersByCategory() {
        billerService.addBiller("Electricity", "ELECTRICITY");
        billerService.addBiller("Water", "WATER");

        assertEquals(1,
                billerService.getActiveBillersByCategory("ELECTRICITY").size());
    }
}
