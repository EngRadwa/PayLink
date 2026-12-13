package com.paylink.biller;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BillerService {

    private final BillerRepository billerRepository;

    public BillerService(BillerRepository billerRepository) {
        this.billerRepository = billerRepository;
    }

    @Transactional
    public Biller addBiller(String name, String category) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Biller name is required");
        }

        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Biller category is required");
        }

        if (billerRepository.findByNameIgnoreCase(name).isPresent()) {
            throw new IllegalArgumentException("Biller already exists");
        }

        return billerRepository.save(new Biller(name, category));
    }

    public List<Biller> getActiveBillers() {
        return billerRepository.findByActiveTrue();
    }

    public List<Biller> getActiveBillersByCategory(String category) {
        return billerRepository.findByCategoryAndActiveTrue(category);
    }

    @Transactional
    public void deactivateBiller(Long billerId) {
        Biller biller = getBiller(billerId);
        biller.deactivate();
    }

    @Transactional
    public void activateBiller(Long billerId) {
        Biller biller = getBiller(billerId);
        biller.activate();
    }

    private Biller getBiller(Long billerId) {
        return billerRepository.findById(billerId)
                .orElseThrow(() -> new IllegalArgumentException("Biller not found"));
    }
}
