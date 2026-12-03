package de.redline.backend.repository;

import de.redline.backend.entity.RentalStationEntity;
import de.redline.backend.entity.TenantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RentalStationRepository extends JpaRepository<RentalStationEntity, Long> {

  List<RentalStationEntity> findByTenant(TenantEntity tenant);

  Optional<RentalStationEntity> findByTenantAndCode(TenantEntity tenant, String code);

  List<RentalStationEntity> findByTenantAndAirport(TenantEntity tenant, boolean airport);
}