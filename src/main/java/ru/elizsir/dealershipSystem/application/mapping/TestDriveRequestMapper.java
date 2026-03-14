package ru.elizsir.dealershipSystem.application.mapping;

import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import ru.elizsir.dealershipSystem.application.dto.TestDriveRequestDTO;
import ru.elizsir.dealershipSystem.domain.entities.cars.Car;
import ru.elizsir.dealershipSystem.domain.entities.testDrive.TestDriveRequest;
import ru.elizsir.dealershipSystem.domain.users.User;

import java.time.Instant;
import java.util.UUID;

@AllArgsConstructor
public class TestDriveRequestMapper {
    private final ModelMapper modelMapper;

    public TestDriveRequest toModel(TestDriveRequestDTO testDriveRequestDTO, User client, Car car){
        Instant createdAt = modelMapper.map(testDriveRequestDTO.getCreatedAt(), Instant.class);
        Instant updatedAt = modelMapper.map(testDriveRequestDTO.getUpdatedAt(), Instant.class);
        boolean isDeleted = modelMapper.map(testDriveRequestDTO.isDeleted(), boolean.class);
        UUID id = modelMapper.map(testDriveRequestDTO.getCarId(), UUID.class);

        return TestDriveRequest.builder()
                .createdAt(createdAt)
                .id(id)
                .updatedAt(updatedAt)
                .isDeleted(isDeleted)
                .client(client)
                .car(car)
                .startTime(testDriveRequestDTO.getStartTime())
                .build();
    }

    public TestDriveRequestDTO toDTO(TestDriveRequest testDriveRequest){
        return new TestDriveRequestDTO(
                testDriveRequest.getClient().getId(),
                testDriveRequest.getCar().getId(),
                testDriveRequest.getStartTime(),
                testDriveRequest.getId(),
                testDriveRequest.getCreatedAt().toString(),
                testDriveRequest.getUpdatedAt().toString(),
                testDriveRequest.isDeleted()
        );
    }
}