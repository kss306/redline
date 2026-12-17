package de.redline.backend.service.generator;

import de.redline.backend.repository.audit.AuditLogRepository;
import de.redline.backend.repository.auth.AppUserRepository;
import de.redline.backend.repository.auth.PermissionRepository;
import de.redline.backend.repository.auth.RolePermissionRepository;
import de.redline.backend.repository.auth.RoleRepository;
import de.redline.backend.repository.auth.UserRoleAssignmentRepository;
import de.redline.backend.repository.booking.BookingAccountingRepository;
import de.redline.backend.repository.booking.BookingExtraRepository;
import de.redline.backend.repository.booking.BookingPassengerRepository;
import de.redline.backend.repository.booking.ExtraServiceRepository;
import de.redline.backend.repository.booking.MonthlyStatementRepository;
import de.redline.backend.repository.booking.PaymentTransactionRepository;
import de.redline.backend.repository.booking.RatePlanRepository;
import de.redline.backend.repository.booking.RentalBookingRepository;
import de.redline.backend.repository.booking.RentalStationRepository;
import de.redline.backend.repository.config.AppConfigBundleRepository;
import de.redline.backend.repository.config.AppConfigItemRepository;
import de.redline.backend.repository.config.ConfigBundleRepository;
import de.redline.backend.repository.config.ConfigItemRepository;
import de.redline.backend.repository.customer.CustomerRepository;
import de.redline.backend.repository.customer.LoyaltyTierRepository;
import de.redline.backend.repository.fleet.DamageReportRepository;
import de.redline.backend.repository.fleet.FleetVehicleRepository;
import de.redline.backend.repository.fleet.InspectionRecordRepository;
import de.redline.backend.repository.fleet.MaintenanceScheduleRepository;
import de.redline.backend.repository.fleet.VehicleCategoryRateRepository;
import de.redline.backend.repository.fleet.VehicleCategoryRepository;
import de.redline.backend.repository.fleet.VehicleEquipmentAssignmentRepository;
import de.redline.backend.repository.fleet.VehicleEquipmentTypeRepository;
import de.redline.backend.repository.fleet.VehicleMakeRepository;
import de.redline.backend.repository.fleet.VehicleModelRepository;
import de.redline.backend.repository.session.CustomerSessionRepository;
import de.redline.backend.repository.session.TestRunRepository;
import de.redline.backend.repository.session.TestRunSessionSampleRepository;
import de.redline.backend.repository.tenant.TenantRepository;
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
  private final CustomerSessionRepository customerSessionRepository;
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
  private final TestRunSessionSampleRepository testRunSessionSampleRepository;
  private final TestRunRepository testRunRepository;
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
    customerSessionRepository.deleteAll();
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
    testRunSessionSampleRepository.deleteAll();
    testRunRepository.deleteAll();
    tenantRepository.deleteAll();
    log.info("Reset complete.");
  }
}
