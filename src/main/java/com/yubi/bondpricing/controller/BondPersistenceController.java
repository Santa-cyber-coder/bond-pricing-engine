package com.yubi.bondpricing.controller;

import com.yubi.bondpricing.model.Bond;
import com.yubi.bondpricing.persistence.BondPersistenceService;
import com.yubi.bondpricing.cashflow.CouponFrequency;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/bonds")
public class BondPersistenceController {

    private final BondPersistenceService persistenceService;

    public BondPersistenceController(
            BondPersistenceService persistenceService) {
        this.persistenceService = persistenceService;
    }

    @PostMapping
    public ResponseEntity<Bond> createBond(
            @Valid @RequestBody CreateBondRequest request) {

        Bond bond = new Bond(
                request.bondId(),
                request.faceValue(),
                request.couponRate(),
                request.frequency(),
                request.issueDate(),
                request.maturityDate()
        );

        Bond savedBond = persistenceService.createBond(bond);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedBond);
    }

    @GetMapping("/{bondId}")
    public ResponseEntity<Bond> getBond(
            @PathVariable String bondId) {

        return persistenceService.findBondById(bondId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public record CreateBondRequest(

            @NotBlank(message = "Bond ID is required")
            @Size(max = 50, message = "Bond ID cannot exceed 50 characters")
            String bondId,

            @NotNull(message = "Face value is required")
            @DecimalMin(value = "0.0001", message = "Face value must be greater than zero")
            BigDecimal faceValue,

            @NotNull(message = "Coupon rate is required")
            @DecimalMin(value = "0.0", message = "Coupon rate cannot be negative")
            BigDecimal couponRate,

            @NotNull(message = "Coupon frequency is required")
            CouponFrequency frequency,

            @NotNull(message = "Issue date is required")
            LocalDate issueDate,

            @NotNull(message = "Maturity date is required")
            LocalDate maturityDate

    ) {
    }
}