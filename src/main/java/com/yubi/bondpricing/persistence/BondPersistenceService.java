package com.yubi.bondpricing.persistence;

import com.yubi.bondpricing.exception.BondAlreadyExistsException;
import com.yubi.bondpricing.model.Bond;
import com.yubi.bondpricing.persistence.entity.BondEntity;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class BondPersistenceService {

    private final BondRepository bondRepository;

    public BondPersistenceService(BondRepository bondRepository) {
        this.bondRepository = bondRepository;
    }

    @Transactional
    public Bond createBond(Bond bond) {

        BondEntity entity = new BondEntity(
                bond.getBondId(),
                bond.getFaceValue(),
                bond.getCouponRate(),
                bond.getFrequency(),
                bond.getIssueDate(),
                bond.getMaturityDate()
        );

        try {
            BondEntity saved = bondRepository.saveAndFlush(entity);
            return toDomainModel(saved);

        } catch (DataIntegrityViolationException exception) {
            throw new BondAlreadyExistsException(bond.getBondId());
        }
    }

    @Transactional(readOnly = true)
    public Optional<Bond> findBondById(String bondId) {

        return bondRepository.findById(bondId)
                .map(this::toDomainModel);
    }

    private Bond toDomainModel(BondEntity entity) {

        return new Bond(
                entity.getBondId(),
                entity.getFaceValue(),
                entity.getCouponRate(),
                entity.getFrequency(),
                entity.getIssueDate(),
                entity.getMaturityDate()
        );
    }
}