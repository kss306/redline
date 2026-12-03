package de.redline.backend.service;

import de.redline.backend.AbstractIntegrationTest;
import de.redline.backend.dto.request.DataGeneratorRequest;
import de.redline.backend.dto.response.DataGeneratorResponse;
import de.redline.backend.repository.fleet.FleetVehicleRepository;
import de.redline.backend.repository.booking.RentalBookingRepository;
import de.redline.backend.repository.customer.CustomerRepository;
import de.redline.backend.repository.tenant.TenantRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

class DataGeneratorServiceTest extends AbstractIntegrationTest {

  @Autowired
  private DataGeneratorService dataGeneratorService;

  @Autowired
  private TenantRepository tenantRepository;

  @Autowired
  private FleetVehicleRepository fleetVehicleRepository;

  @Autowired
  private CustomerRepository customerRepository;

  @Autowired
  private RentalBookingRepository rentalBookingRepository;

  @Test
  void shouldGenerateMinimalDataSet() {
    DataGeneratorRequest request = new DataGeneratorRequest(5, 5, 3, true);

    DataGeneratorResponse response = dataGeneratorService.generate(request);

    assertThat(response.tenantsCreated()).isGreaterThan(0);
    assertThat(response.vehiclesCreated()).isGreaterThanOrEqualTo(5);
    assertThat(response.customersCreated()).isGreaterThanOrEqualTo(5);
    assertThat(response.totalRecordsCreated()).isGreaterThan(0);
    assertThat(response.durationMs()).isGreaterThanOrEqualTo(0);

    assertThat(tenantRepository.count()).isGreaterThan(0);
    assertThat(fleetVehicleRepository.count()).isGreaterThanOrEqualTo(5);
    assertThat(customerRepository.count()).isGreaterThanOrEqualTo(5);
    assertThat(rentalBookingRepository.count()).isGreaterThanOrEqualTo(3);
  }

  @Test
  void shouldResetDataWhenResetFirstIsTrue() {
    dataGeneratorService.generate(new DataGeneratorRequest(10, 10, 5, false));
    long vehiclesBefore = fleetVehicleRepository.count();

    dataGeneratorService.generate(new DataGeneratorRequest(3, 3, 2, true));
    long vehiclesAfter = fleetVehicleRepository.count();

    assertThat(vehiclesAfter).isLessThan(vehiclesBefore);
  }

  @Test
  void shouldReturnCorrectDurationMetric() {
    DataGeneratorResponse response = dataGeneratorService.generate(
        new DataGeneratorRequest(2, 2, 1, true)
    );

    assertThat(response.durationMs()).isGreaterThan(0);
  }
}