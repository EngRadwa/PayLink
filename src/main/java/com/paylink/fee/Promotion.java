package com.paylink.fee;

import com.paylink.biller.Biller;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.time.LocalDate;

@Entity
public class Promotion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "biller_id", nullable = false)
    private Biller biller;

    private LocalDate startDate;
    private LocalDate endDate;

    private boolean active;

    protected Promotion() {
    }

    public Promotion(Biller biller, LocalDate startDate, LocalDate endDate) {
        if (biller == null) {
            throw new IllegalArgumentException("Biller is required");
        }

        if (startDate == null || endDate == null || endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Invalid promotion dates");
        }

        this.biller = biller;
        this.startDate = startDate;
        this.endDate = endDate;
        this.active = true;
    }

    public boolean isActiveOn(LocalDate date) {
        return active
                && !date.isBefore(startDate)
                && !date.isAfter(endDate);
    }

    public void deactivate() {
        this.active = false;
    }

    public Long getId() {
        return id;
    }

    public Biller getBiller() {
        return biller;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public boolean isActive() {
        return active;
    }
}
