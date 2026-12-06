package com.yubi.bondpricing.persistence.entity;

import com.yubi.bondpricing.cashflow.CouponFrequency;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import org.springframework.data.domain.Persistable;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "bonds")
public class BondEntity implements Persistable<String> {

    @Id
    @Column(name = "bond_id", nullable = false, length = 50)
    private String bondId;

    @Column(name = "face_value", nullable = false, precision = 19, scale = 4)
    private BigDecimal faceValue;

    @Column(name = "coupon_rate", nullable = false, precision = 12, scale = 8)
    private BigDecimal couponRate;

    @Enumerated(EnumType.STRING)
    @Column(name = "frequency", nullable = false, length = 20)
    private CouponFrequency frequency;

    @Column(name = "issue_date", nullable = false)
    private LocalDate issueDate;

    @Column(name = "maturity_date", nullable = false)
    private LocalDate maturityDate;

    @Transient
    private boolean newEntity = true;

    protected BondEntity() {
        // Required by JPA
    }

    public BondEntity(
            String bondId,
            BigDecimal faceValue,
            BigDecimal couponRate,
            CouponFrequency frequency,
            LocalDate issueDate,
            LocalDate maturityDate) {

        this.bondId = bondId;
        this.faceValue = faceValue;
        this.couponRate = couponRate;
        this.frequency = frequency;
        this.issueDate = issueDate;
        this.maturityDate = maturityDate;
    }

    @Override
    public String getId() {
        return bondId;
    }

    @Override
    public boolean isNew() {
        return newEntity;
    }

    @PostPersist
    @PostLoad
    private void markNotNew() {
        this.newEntity = false;
    }

    public String getBondId() { return bondId; }
    public BigDecimal getFaceValue() { return faceValue; }
    public BigDecimal getCouponRate() { return couponRate; }
    public CouponFrequency getFrequency() { return frequency; }
    public LocalDate getIssueDate() { return issueDate; }
    public LocalDate getMaturityDate() { return maturityDate; }
}