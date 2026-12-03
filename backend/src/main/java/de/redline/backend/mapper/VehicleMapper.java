package de.redline.backend.mapper;

import de.redline.backend.dto.response.VehicleResponse;
import de.redline.backend.entity.fleet.FleetVehicleEntity;
import org.springframework.stereotype.Component;

@Component
public class VehicleMapper {

  public VehicleResponse toResponse(FleetVehicleEntity vehicle) {
    return new VehicleResponse(
        vehicle.getId(),
        vehicle.getVin(),
        vehicle.getMake().getName(),
        vehicle.getModel().getName(),
        vehicle.getCategory().getName(),
        vehicle.getCategory().getCode(),
        vehicle.getCurrentStatus(),
        vehicle.getRegistrationPlate(),
        vehicle.getModelYear(),
        vehicle.getColorName(),
        vehicle.getFuelType(),
        vehicle.getTransmission(),
        vehicle.getSeatCount()
    );
  }
}