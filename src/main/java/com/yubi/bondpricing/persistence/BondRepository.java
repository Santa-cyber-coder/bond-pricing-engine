package com.yubi.bondpricing.persistence;

import com.yubi.bondpricing.persistence.entity.BondEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BondRepository extends JpaRepository<BondEntity, String> {
}