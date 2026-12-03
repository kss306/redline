package de.redline.backend.service.generator;

import de.redline.backend.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class GeneratorResetService {

  private final AuditLogRepository auditLogRepository;
  private final MonthlyStatementRepository monthlyStatementRepository;
  private final PaymentTransactionRepository paymentTransactionRepository;
  private final BookingAccountingRepository bookingAccountingRepository;
  private final BookingExtraRepository bookingExtraRepository;
  private final BookingPassengerRepository bookingPassengerRepository;
  private final RentalBookingRepository rentalBookingRepository;
  private final VehicleEquipmentAssignmentRepository vehicleEquipmentAssignmentRepository;
  private final DamageReportRepository damageReportRepository;
  private final MaintenanceScheduleRepository maintenanceScheduleRepository;
  private final InspectionRecordRepository inspectionRecordRepository;
  private final FleetVehicleRepository fleetVehicleRepository;
  private final ConfigItemRepository configItemRepository;
  private final ConfigBundleRepository configBundleRepository;
  private final AppConfigItemRepository appConfigItemRepository;
  private final AppConfigBundleRepository appConfigBundleRepository;
  private final UserRoleAssignmentRepository userRoleAssignmentRepository;
  private final RolePermissionRepository rolePermissionRepository;
  private final RoleRepository roleRepository;
  private final PermissionRepository permissionRepository;
  private final AppUserRepository appUserRepository;
  private final CustomerRepository customerRepository;
  private final VehicleCategoryRateRepository vehicleCategoryRateRepository;
  private final RatePlanRepository ratePlanRepository;
  private final ExtraServiceRepository extraServiceRepository;
  private final LoyaltyTierRepository loyaltyTierRepository;
  private final RentalStationRepository rentalStationRepository;
  private final VehicleEquipmentTypeRepository vehicleEquipmentTypeRepository;
  private final VehicleModelRepository vehicleModelRepository;
  private final VehicleMakeRepository vehicleMakeRepository;
  private final VehicleCategoryRepository vehicleCategoryRepository;
  private final TenantRepository tenantRepository;

  @Transactional
  public void resetAll() {
    log.info("Resetting all generated data...");
    auditLogRepository.deleteAll();
    monthlyStatementRepository.deleteAll();
    paymentTransactionRepository.deleteAll();
    bookingAccountingRepository.deleteAll();
    bookingExtraRepository.deleteAll();
    bookingPassengerRepository.deleteAll();
    rentalBookingRepository.deleteAll();
    vehicleEquipmentAssignmentRepository.deleteAll();
    damageReportRepository.deleteAll();
    maintenanceScheduleRepository.deleteAll();
    inspectionRecordRepository.deleteAll();
    fleetVehicleRepository.deleteAll();
    configItemRepository.deleteAll();
    configBundleRepository.deleteAll();
    appConfigItemRepository.deleteAll();
    appConfigBundleRepository.deleteAll();
    userRoleAssignmentRepository.deleteAll();
    rolePermissionRepository.deleteAll();
    roleRepository.deleteAll();
    permissionRepository.deleteAll();
    appUserRepository.deleteAll();
    customerRepository.deleteAll();
    vehicleCategoryRateRepository.deleteAll();
    ratePlanRepository.deleteAll();
    extraServiceRepository.deleteAll();
    loyaltyTierRepository.deleteAll();
    rentalStationRepository.deleteAll();
    vehicleEquipmentTypeRepository.deleteAll();
    vehicleModelRepository.deleteAll();
    vehicleMakeRepository.deleteAll();
    vehicleCategoryRepository.deleteAll();
    tenantRepository.deleteAll();
    log.info("Reset complete.");
  }
}
