package de.redline.backend.repository.booking;

import de.redline.backend.entity.booking.RentalStationEntity;
import de.redline.backend.entity.tenant.TenantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RentalStationRepository extends JpaRepository<RentalStationEntity, Long> {

  List<RentalStationEntity> findByTenant(TenantEntity tenant);

  Optional<RentalStationEntity> findByTenantAndCode(TenantEntity tenant, String code);

  List<RentalStationEntity> findByTenantAndAirport(TenantEntity tenant, boolean airport);
}