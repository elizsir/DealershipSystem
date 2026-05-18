package ru.elizsir.application.dto.response;

import lombok.Value;
import ru.elizsir.domain.enums.CarColor;

@Value
public class CarResponseDTO {
    String carId;
    String brand;
    String model;
    Double cost;
    CarColor color;
    String transmission;
    String rudder;
    String interior;
    String wheels;
    String fuel;
    String vehicleDrive;
    int power;
    int engineCapacity;
    String body;
}