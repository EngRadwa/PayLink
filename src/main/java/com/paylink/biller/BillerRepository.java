package com.paylink.biller;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BillerRepository extends JpaRepository<Biller, Long> {

    List<Biller> findByActiveTrue();

    List<Biller> findByCategoryAndActiveTrue(String category);

    Optional<Biller> findByNameIgnoreCase(String name);
}
