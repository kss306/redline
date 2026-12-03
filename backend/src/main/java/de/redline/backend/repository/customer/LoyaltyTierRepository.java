package de.redline.backend.repository.customer;

import de.redline.backend.entity.customer.LoyaltyTierEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LoyaltyTierRepository extends JpaRepository<LoyaltyTierEntity, Long> {

  Optional<LoyaltyTierEntity> findByName(String name);
}