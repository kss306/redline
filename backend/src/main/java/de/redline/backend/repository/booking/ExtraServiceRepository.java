package de.redline.backend.repository.booking;

import de.redline.backend.entity.booking.ExtraServiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExtraServiceRepository extends JpaRepository<ExtraServiceEntity, Long> {

  Optional<ExtraServiceEntity> findByCode(String code);

  List<ExtraServiceEntity> findByInsurance(boolean insurance);
}